package com.grioteproject.platform.content.api;

import com.grioteproject.platform.content.api.dto.AnnouncementResponse;
import com.grioteproject.platform.content.api.dto.ScheduleRequest;
import com.grioteproject.platform.content.application.AnnouncementChanges;
import com.grioteproject.platform.content.application.AnnouncementDraft;
import com.grioteproject.platform.content.application.AnnouncementService;
import com.grioteproject.platform.shared.dto.MessageResponse;
import com.grioteproject.platform.shared.security.CurrentAccount;
import com.grioteproject.platform.shared.web.FormFields;
import com.grioteproject.platform.storage.api.Uploads;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/announcements")
public class AnnouncementController {

    private final AnnouncementService announcements;

    AnnouncementController(AnnouncementService announcements) {
        this.announcements = announcements;
    }

    @GetMapping
    public List<AnnouncementResponse> published() {
        return announcements.listPublished().stream().map(AnnouncementResponse::of).toList();
    }

    @GetMapping("/{id}")
    public AnnouncementResponse get(@PathVariable Long id, Authentication authentication) {
        return AnnouncementResponse.of(announcements.requireVisible(CurrentAccount.viewer(authentication), id));
    }

    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public List<AnnouncementResponse> all() {
        return announcements.listAll().stream().map(AnnouncementResponse::of).toList();
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public AnnouncementResponse create(@RequestParam(required = false) String title,
                                       @RequestParam(required = false) String content,
                                       @RequestParam(name = "is_featured", required = false) String featured,
                                       @RequestParam(required = false) String priority,
                                       @RequestPart(name = "cover", required = false) MultipartFile cover,
                                       Authentication authentication) {
        AnnouncementDraft draft = new AnnouncementDraft(title, content,
                Boolean.TRUE.equals(FormFields.bool(featured, "is_featured")),
                orZero(FormFields.smallInt(priority, "priority")));
        return AnnouncementResponse.of(announcements.create(CurrentAccount.id(authentication), draft, Uploads.of(cover)));
    }

    @PatchMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public AnnouncementResponse update(@PathVariable Long id,
                                       @RequestParam(required = false) String title,
                                       @RequestParam(required = false) String content,
                                       @RequestParam(name = "is_featured", required = false) String featured,
                                       @RequestParam(required = false) String priority,
                                       @RequestPart(name = "cover", required = false) MultipartFile cover) {
        AnnouncementChanges changes = new AnnouncementChanges(title, content, FormFields.bool(featured, "is_featured"),
                FormFields.smallInt(priority, "priority"));
        return AnnouncementResponse.of(announcements.update(id, changes, Uploads.of(cover)));
    }

    @PatchMapping("/{id}/publish")
    @PreAuthorize("hasRole('ADMIN')")
    public AnnouncementResponse publish(@PathVariable Long id) {
        return AnnouncementResponse.of(announcements.publish(id));
    }

    @PatchMapping("/{id}/archive")
    @PreAuthorize("hasRole('ADMIN')")
    public AnnouncementResponse archive(@PathVariable Long id) {
        return AnnouncementResponse.of(announcements.archive(id));
    }

    @PatchMapping("/{id}/schedule")
    @PreAuthorize("hasRole('ADMIN')")
    public AnnouncementResponse schedule(@PathVariable Long id, @Valid @RequestBody ScheduleRequest request) {
        return AnnouncementResponse.of(announcements.schedule(id, request.scheduledAt()));
    }

    @PatchMapping("/{id}/unschedule")
    @PreAuthorize("hasRole('ADMIN')")
    public AnnouncementResponse unschedule(@PathVariable Long id) {
        return AnnouncementResponse.of(announcements.unschedule(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public MessageResponse delete(@PathVariable Long id) {
        announcements.delete(id);
        return new MessageResponse("Annonce supprimée avec succès.");
    }

    private static int orZero(Integer value) {
        return value == null ? 0 : value;
    }
}

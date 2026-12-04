package com.grioteproject.platform.site.api;

import com.grioteproject.platform.shared.dto.MessageResponse;
import com.grioteproject.platform.shared.dto.PageResponse;
import com.grioteproject.platform.shared.paging.PageQuery;
import com.grioteproject.platform.shared.security.CurrentAccount;
import com.grioteproject.platform.site.api.dto.ImageNameRequest;
import com.grioteproject.platform.site.api.dto.MediaImageResponse;
import com.grioteproject.platform.site.application.MediaLibraryService;
import com.grioteproject.platform.storage.api.Uploads;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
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

/** The picture library of the back office. */
@RestController
@RequestMapping("/api/site/media")
@PreAuthorize("hasRole('ADMIN')")
public class MediaController {

    private static final int MAX_PAGE_SIZE = 100;

    private final MediaLibraryService library;

    MediaController(MediaLibraryService library) {
        this.library = library;
    }

    @GetMapping
    public PageResponse<MediaImageResponse> list(@RequestParam(required = false) String search,
                                                 @RequestParam(defaultValue = "1") int page,
                                                 @RequestParam(defaultValue = "24") int limit) {
        PageQuery query = new PageQuery(Math.max(page, 1) - 1, Math.min(Math.max(limit, 1), MAX_PAGE_SIZE));
        return PageResponse.of(library.list(search, query), MediaImageResponse::of);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MediaImageResponse upload(@RequestPart(value = "image", required = false) MultipartFile image,
                                     @RequestParam(required = false) String name, Authentication authentication) {
        return MediaImageResponse.of(library.upload(Uploads.of(image), name, CurrentAccount.id(authentication)));
    }

    @PatchMapping("/{id}")
    public MediaImageResponse rename(@PathVariable Long id, @Valid @RequestBody ImageNameRequest request) {
        return MediaImageResponse.of(library.rename(id, request.name()));
    }

    @DeleteMapping("/{id}")
    public MessageResponse delete(@PathVariable Long id) {
        library.delete(id);
        return new MessageResponse("Image supprimée.");
    }
}

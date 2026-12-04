package com.grioteproject.platform.content.api;

import com.grioteproject.platform.content.api.dto.ArticleResponse;
import com.grioteproject.platform.content.api.dto.CountResponse;
import com.grioteproject.platform.content.api.dto.ScheduleRequest;
import com.grioteproject.platform.content.application.ArticleChanges;
import com.grioteproject.platform.content.application.ArticleDraft;
import com.grioteproject.platform.content.application.ArticleFilter;
import com.grioteproject.platform.content.application.ArticleReviewService;
import com.grioteproject.platform.content.application.ArticleService;
import com.grioteproject.platform.content.domain.model.ArticleKind;
import com.grioteproject.platform.shared.dto.MessageResponse;
import com.grioteproject.platform.shared.dto.ReasonRequest;
import com.grioteproject.platform.shared.publication.Viewer;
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
@RequestMapping("/api/articles")
public class ArticleController {

    private final ArticleService articles;
    private final ArticleReviewService reviews;

    ArticleController(ArticleService articles, ArticleReviewService reviews) {
        this.articles = articles;
        this.reviews = reviews;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ArticleResponse create(@RequestParam(required = false) String title,
                                  @RequestParam(required = false) String subtitle,
                                  @RequestParam(required = false) String content,
                                  @RequestParam(name = "category_id", required = false) String categoryId,
                                  @RequestParam(required = false) String kind,
                                  @RequestParam(required = false) String status,
                                  @RequestParam(required = false) String tags,
                                  @RequestPart(name = "cover", required = false) MultipartFile cover,
                                  Authentication authentication) {
        ArticleDraft draft = new ArticleDraft(title, subtitle, content, FormFields.id(categoryId, "category_id"),
                FormFields.ids(tags), FormFields.status(status), FormFields.choice(kind, ArticleKind.class, "kind"));
        return ArticleResponse.of(articles.create(CurrentAccount.viewer(authentication), draft, Uploads.of(cover)));
    }

    @PatchMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ArticleResponse update(@PathVariable Long id,
                                  @RequestParam(required = false) String title,
                                  @RequestParam(required = false) String subtitle,
                                  @RequestParam(required = false) String content,
                                  @RequestParam(name = "category_id", required = false) String categoryId,
                                  @RequestParam(required = false) String kind,
                                  @RequestParam(required = false) String tags,
                                  @RequestPart(name = "cover", required = false) MultipartFile cover,
                                  Authentication authentication) {
        ArticleChanges changes = new ArticleChanges(title, subtitle, content, FormFields.id(categoryId, "category_id"),
                FormFields.ids(tags), FormFields.choice(kind, ArticleKind.class, "kind"));
        return ArticleResponse.of(articles.update(CurrentAccount.viewer(authentication), id, changes, Uploads.of(cover)));
    }

    @GetMapping
    public List<ArticleResponse> list(@RequestParam(required = false) String status,
                                      @RequestParam(required = false) String kind,
                                      @RequestParam(name = "category_id", required = false) String categoryId,
                                      @RequestParam(name = "author_id", required = false) String authorId,
                                      Authentication authentication) {
        Viewer viewer = CurrentAccount.viewer(authentication);
        return articles.list(viewer, filter(viewer, status, kind, categoryId, authorId)).stream().map(ArticleResponse::of).toList();
    }

    /** Everything the signed-in team member wrote, drafts included. */
    @GetMapping("/mine")
    public List<ArticleResponse> mine(Authentication authentication) {
        Long me = CurrentAccount.id(authentication);
        return articles.list(CurrentAccount.viewer(authentication), new ArticleFilter(null, me, null, null))
                .stream().map(ArticleResponse::of).toList();
    }

    @GetMapping("/count")
    public CountResponse count(@RequestParam(required = false) String status,
                               @RequestParam(required = false) String kind,
                               @RequestParam(name = "category_id", required = false) String categoryId,
                               @RequestParam(name = "author_id", required = false) String authorId,
                               Authentication authentication) {
        Viewer viewer = CurrentAccount.viewer(authentication);
        return new CountResponse(articles.count(viewer, filter(viewer, status, kind, categoryId, authorId)));
    }

    @GetMapping("/{id}")
    public ArticleResponse get(@PathVariable Long id, Authentication authentication) {
        return ArticleResponse.of(articles.read(CurrentAccount.viewer(authentication), id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public MessageResponse delete(@PathVariable Long id, Authentication authentication) {
        articles.delete(CurrentAccount.viewer(authentication), id);
        return new MessageResponse("Article supprimé avec succès.");
    }

    @PatchMapping("/{id}/submit")
    @PreAuthorize("hasRole('ADMIN')")
    public ArticleResponse submit(@PathVariable Long id, Authentication authentication) {
        return ArticleResponse.of(reviews.submit(CurrentAccount.id(authentication), id));
    }

    @PatchMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ArticleResponse approve(@PathVariable Long id) {
        return ArticleResponse.of(reviews.approve(id));
    }

    @PatchMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ArticleResponse reject(@PathVariable Long id, @RequestBody(required = false) ReasonRequest request) {
        return ArticleResponse.of(reviews.reject(id, request == null ? null : request.reason()));
    }

    @PatchMapping("/{id}/archive")
    @PreAuthorize("hasRole('ADMIN')")
    public ArticleResponse archive(@PathVariable Long id) {
        return ArticleResponse.of(reviews.archive(id));
    }

    @PatchMapping("/{id}/unarchive")
    @PreAuthorize("hasRole('ADMIN')")
    public ArticleResponse unarchive(@PathVariable Long id) {
        return ArticleResponse.of(reviews.unarchive(id));
    }

    @PatchMapping("/{id}/schedule")
    @PreAuthorize("hasRole('ADMIN')")
    public ArticleResponse schedule(@PathVariable Long id, @Valid @RequestBody ScheduleRequest request) {
        return ArticleResponse.of(reviews.schedule(id, request.scheduledAt()));
    }

    @PatchMapping("/{id}/unschedule")
    @PreAuthorize("hasRole('ADMIN')")
    public ArticleResponse unschedule(@PathVariable Long id) {
        return ArticleResponse.of(reviews.unschedule(id));
    }

    private static ArticleFilter filter(Viewer viewer, String status, String kind, String categoryId, String authorId) {
        Long author = "me".equals(authorId) ? viewer.accountId() : FormFields.id(authorId, "author_id");
        return new ArticleFilter(FormFields.status(status), author, FormFields.id(categoryId, "category_id"),
                FormFields.choice(kind, ArticleKind.class, "kind"));
    }
}

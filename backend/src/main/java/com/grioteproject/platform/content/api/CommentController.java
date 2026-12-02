package com.grioteproject.platform.content.api;

import com.grioteproject.platform.content.api.dto.CommentRequest;
import com.grioteproject.platform.content.api.dto.CommentResponse;
import com.grioteproject.platform.content.application.CommentService;
import com.grioteproject.platform.shared.dto.MessageResponse;
import com.grioteproject.platform.shared.dto.PageResponse;
import com.grioteproject.platform.shared.dto.ReasonRequest;
import com.grioteproject.platform.shared.paging.PageQuery;
import com.grioteproject.platform.shared.security.CurrentAccount;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Readers talk under the blog; mémoires have no comments. Signing in already requires a confirmed email. */
@RestController
public class CommentController {
    private static final int MAX_PAGE_SIZE = 100;

    private final CommentService comments;

    CommentController(CommentService comments) {
        this.comments = comments;
    }

    @GetMapping("/api/articles/{articleId}/comments")
    public PageResponse<CommentResponse> list(@PathVariable Long articleId,
                                              @RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "20") int limit) {
        return PageResponse.of(comments.list(articleId, query(page, limit)), CommentResponse::of);
    }

    @PostMapping("/api/articles/{articleId}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse add(@PathVariable Long articleId, @Valid @RequestBody CommentRequest request, Authentication authentication) {
        return CommentResponse.of(comments.add(CurrentAccount.id(authentication), articleId, request.content()));
    }

    @DeleteMapping("/api/comments/{id}")
    public MessageResponse delete(@PathVariable Long id, Authentication authentication) {
        comments.delete(CurrentAccount.viewer(authentication), id);
        return new MessageResponse("Commentaire supprimé.");
    }

    @PostMapping("/api/comments/{id}/report")
    public MessageResponse report(@PathVariable Long id, @Valid @RequestBody(required = false) ReasonRequest request,
                                  Authentication authentication) {
        comments.report(CurrentAccount.id(authentication), id, request == null ? null : request.reason());
        return new MessageResponse("Merci, l'équipe va examiner ce commentaire.");
    }

    @GetMapping("/api/comments/reported")
    @PreAuthorize("hasRole('ADMIN')")
    public PageResponse<CommentResponse> reported(@RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "20") int limit) {
        return PageResponse.of(comments.listReported(query(page, limit)), CommentResponse::of);
    }

    @PatchMapping("/api/comments/{id}/dismiss-reports")
    @PreAuthorize("hasRole('ADMIN')")
    public MessageResponse dismiss(@PathVariable Long id) {
        comments.dismissReports(id);
        return new MessageResponse("Signalements classés.");
    }

    /** The frontend counts pages from 1; the domain from 0. */
    private static PageQuery query(int page, int limit) {
        return new PageQuery(Math.max(page, 1) - 1, Math.min(Math.max(limit, 1), MAX_PAGE_SIZE));
    }
}

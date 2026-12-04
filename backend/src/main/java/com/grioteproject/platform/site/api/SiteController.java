package com.grioteproject.platform.site.api;

import com.grioteproject.platform.shared.security.CurrentAccount;
import com.grioteproject.platform.site.api.dto.SiteChangesRequest;
import com.grioteproject.platform.site.application.SiteContentService;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Every visitor reads the changed values of the site; only the back office writes them. */
@RestController
@RequestMapping("/api/site")
public class SiteController {

    private final SiteContentService site;

    SiteController(SiteContentService site) {
        this.site = site;
    }

    @GetMapping
    public Map<String, String> entries() {
        return site.listEntries();
    }

    @PatchMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, String> apply(@Valid @RequestBody SiteChangesRequest request, Authentication authentication) {
        return site.apply(request.toChanges(), CurrentAccount.id(authentication));
    }
}

package com.grioteproject.platform.site.api.dto;

import com.grioteproject.platform.site.application.SiteChanges;

import jakarta.validation.constraints.NotEmpty;

import java.util.Map;

/** A new value by key; a null value brings the original of the web app back. */
public record SiteChangesRequest(@NotEmpty(message = "Aucune modification à enregistrer.") Map<String, String> entries) {

    public SiteChanges toChanges() {
        return new SiteChanges(entries);
    }
}

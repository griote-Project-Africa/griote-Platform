package com.grioteproject.platform.taxonomy.api.dto;

import com.grioteproject.platform.taxonomy.application.CategoryChanges;

import jakarta.validation.constraints.Size;

/** Used to create and to update: on an update a missing field stays as it is. */
public record CategoryRequest(@Size(max = 100) String name, @Size(max = 2000) String description, @Size(max = 7) String color) {

    public CategoryChanges toChanges() {
        return new CategoryChanges(name, description, color);
    }
}

package com.grioteproject.platform.taxonomy.api.dto;

import jakarta.validation.constraints.Size;

public record TagRequest(@Size(max = 50) String name) {
}

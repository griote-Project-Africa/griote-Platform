package com.grioteproject.platform.shared.dto;

import jakarta.validation.constraints.Size;

/** The reason an admin gives when rejecting a depot or an article; optional. */
public record ReasonRequest(@Size(max = 2000) String reason) {
}

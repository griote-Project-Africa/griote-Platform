package com.grioteproject.platform.depot.api.dto;

import jakarta.validation.constraints.Size;

/** The reason an admin gives when rejecting a depot; optional. */
public record ReasonRequest(@Size(max = 2000) String reason) {
}

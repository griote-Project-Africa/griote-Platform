package com.grioteproject.platform.account.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** A body holding only an address: resending a verification link, asking for a password reset. */
public record EmailRequest(@NotBlank @Email String email) {
}

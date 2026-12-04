package com.grioteproject.platform.shared.dto;

/** The body of an action that has nothing to return but a sentence for the person who triggered it. */
public record MessageResponse(String message) {
}

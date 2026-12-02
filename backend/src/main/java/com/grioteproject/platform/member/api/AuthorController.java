package com.grioteproject.platform.member.api;

import com.grioteproject.platform.member.api.dto.AuthorResponse;
import com.grioteproject.platform.member.api.dto.ContactRequest;
import com.grioteproject.platform.member.application.AuthorService;
import com.grioteproject.platform.shared.dto.MessageResponse;
import com.grioteproject.platform.shared.security.CurrentAccount;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** The verified authors of the platform: a public page for each, and a relay to write to them. */
@RestController
@RequestMapping("/api/authors")
public class AuthorController {

    private final AuthorService authors;

    AuthorController(AuthorService authors) {
        this.authors = authors;
    }

    @GetMapping("/{id}")
    public AuthorResponse get(@PathVariable Long id) {
        return AuthorResponse.of(authors.find(id));
    }

    @PostMapping("/{id}/contact")
    public MessageResponse contact(@PathVariable Long id, @Valid @RequestBody ContactRequest request, Authentication authentication) {
        authors.contact(CurrentAccount.id(authentication), id, request.message());
        return new MessageResponse("Votre message a été transmis à l'auteur.");
    }
}

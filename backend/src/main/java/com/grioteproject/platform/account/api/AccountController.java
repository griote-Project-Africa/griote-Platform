package com.grioteproject.platform.account.api;

import com.grioteproject.platform.account.api.dto.PasswordChangeRequest;
import com.grioteproject.platform.account.application.AccountSettingsService;
import com.grioteproject.platform.shared.dto.MessageResponse;
import com.grioteproject.platform.shared.security.CurrentAccount;

import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** What a signed-in member does to their own account, under the {@code /api/users/me} routes the frontend uses. */
@RestController
@RequestMapping("/api/users/me")
public class AccountController {

    private final AccountSettingsService settings;
    private final RefreshCookie cookie;

    AccountController(AccountSettingsService settings, RefreshCookie cookie) {
        this.settings = settings;
        this.cookie = cookie;
    }

    @PostMapping("/change-password")
    public MessageResponse changePassword(@Valid @RequestBody PasswordChangeRequest request, Authentication authentication) {
        settings.changePassword(CurrentAccount.id(authentication), request.oldPassword(), request.newPassword());
        return new MessageResponse("Mot de passe mis à jour avec succès.");
    }

    @DeleteMapping
    public ResponseEntity<MessageResponse> deleteAccount(Authentication authentication) {
        settings.deleteAccount(CurrentAccount.id(authentication));
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.clear())
                .body(new MessageResponse("Compte supprimé avec succès."));
    }
}

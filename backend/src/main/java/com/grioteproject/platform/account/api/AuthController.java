package com.grioteproject.platform.account.api;

import com.grioteproject.platform.account.api.dto.EmailRequest;
import com.grioteproject.platform.account.api.dto.LoginRequest;
import com.grioteproject.platform.account.api.dto.LoginResponse;
import com.grioteproject.platform.account.api.dto.PasswordChangeRequest;
import com.grioteproject.platform.account.api.dto.RefreshResponse;
import com.grioteproject.platform.account.api.dto.RegisterRequest;
import com.grioteproject.platform.account.api.dto.ResetPasswordRequest;
import com.grioteproject.platform.account.application.AccountSettingsService;
import com.grioteproject.platform.account.application.AccountSummary;
import com.grioteproject.platform.account.application.EmailVerificationService;
import com.grioteproject.platform.account.application.PasswordResetService;
import com.grioteproject.platform.account.application.Session;
import com.grioteproject.platform.account.application.SignInService;
import com.grioteproject.platform.account.application.SignUpService;
import com.grioteproject.platform.shared.dto.ApiError;
import com.grioteproject.platform.shared.dto.MessageResponse;
import com.grioteproject.platform.shared.exception.ErrorCode;
import com.grioteproject.platform.shared.exception.UnauthenticatedException;
import com.grioteproject.platform.shared.security.CurrentAccount;
import com.grioteproject.platform.shared.web.RequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final SignUpService signUp;
    private final SignInService signIn;
    private final EmailVerificationService verification;
    private final PasswordResetService passwordReset;
    private final AccountSettingsService settings;
    private final RefreshCookie cookie;

    AuthController(SignUpService signUp, SignInService signIn, EmailVerificationService verification,
                   PasswordResetService passwordReset, AccountSettingsService settings, RefreshCookie cookie) {
        this.signUp = signUp;
        this.signIn = signIn;
        this.verification = verification;
        this.passwordReset = passwordReset;
        this.settings = settings;
        this.cookie = cookie;
    }

    @PostMapping("/register")
    public ResponseEntity<MessageResponse> register(@Valid @RequestBody RegisterRequest request, HttpServletRequest http) {
        AccountSummary account = signUp.register(request.toRegistration());
        http.setAttribute(RequestAttributes.ACCOUNT_ID, account.id());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new MessageResponse("Compte créé. Vérifiez votre email pour l'activer."));
    }

    @GetMapping("/verify-email")
    public MessageResponse verifyEmail(@RequestParam(required = false) String token) {
        verification.verify(token);
        return new MessageResponse("Email vérifié avec succès.");
    }

    @PostMapping("/resend-verification")
    public MessageResponse resendVerification(@Valid @RequestBody EmailRequest request) {
        verification.resend(request.email());
        return new MessageResponse("Si un compte non vérifié existe pour cette adresse, un nouveau lien vient d'être envoyé.");
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request, HttpServletRequest http) {
        Session session = signIn.login(request.toCredentials());
        http.setAttribute(RequestAttributes.ACCOUNT_ID, session.account().id());
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.set(session.refreshToken()))
                .body(LoginResponse.of(session));
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@CookieValue(name = RefreshCookie.NAME, required = false) String refreshToken,
                                     HttpServletRequest http) {
        try {
            Session session = signIn.refresh(refreshToken);
            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, cookie.set(session.refreshToken()))
                    .body(RefreshResponse.of(session));
        } catch (UnauthenticatedException refused) {
            // A refused cookie is dead weight in the browser: clear it as the error goes out.
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .header(HttpHeaders.SET_COOKIE, cookie.clear())
                    .body(ApiError.of(ErrorCode.UNAUTHENTICATED, refused.getMessage(), http.getRequestURI()));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<MessageResponse> logout(@CookieValue(name = RefreshCookie.NAME, required = false) String refreshToken) {
        signIn.logout(refreshToken);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.clear())
                .body(new MessageResponse("Déconnexion réussie."));
    }

    @PostMapping("/request-password-reset")
    public MessageResponse requestPasswordReset(@Valid @RequestBody EmailRequest request) {
        passwordReset.request(request.email());
        return new MessageResponse("Si un compte existe pour cette adresse, un lien de réinitialisation vient d'être envoyé.");
    }

    @PostMapping("/reset-password")
    public MessageResponse resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        passwordReset.reset(request.token(), request.newPassword());
        return new MessageResponse("Mot de passe réinitialisé avec succès.");
    }

    @PutMapping("/change-password")
    public MessageResponse changePassword(@Valid @RequestBody PasswordChangeRequest request, Authentication authentication) {
        settings.changePassword(CurrentAccount.id(authentication), request.oldPassword(), request.newPassword());
        return new MessageResponse("Mot de passe modifié avec succès.");
    }
}

package com.grioteproject.platform.member.api;

import com.grioteproject.platform.account.domain.model.AccountSearch;
import com.grioteproject.platform.account.domain.model.Role;
import com.grioteproject.platform.member.api.dto.AdminCreateRequest;
import com.grioteproject.platform.member.api.dto.AdminUserRequest;
import com.grioteproject.platform.member.api.dto.MemberPageResponse;
import com.grioteproject.platform.member.api.dto.MemberResponse;
import com.grioteproject.platform.member.api.dto.RoleRequest;
import com.grioteproject.platform.member.application.MemberAdminService;
import com.grioteproject.platform.shared.dto.MessageResponse;
import com.grioteproject.platform.shared.paging.PageQuery;
import com.grioteproject.platform.shared.security.CurrentAccount;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {
    private static final int MAX_PAGE_SIZE = 100;

    private final MemberAdminService members;

    AdminUserController(MemberAdminService members) {
        this.members = members;
    }

    @GetMapping
    public MemberPageResponse list(@RequestParam(defaultValue = "1") int page,
                                   @RequestParam(defaultValue = "10") int limit,
                                   @RequestParam(required = false) Role role,
                                   @RequestParam(required = false) String email,
                                   @RequestParam(required = false) String name) {
        // The frontend counts pages from 1; the domain from 0.
        PageQuery query = new PageQuery(Math.max(page, 1) - 1, Math.min(Math.max(limit, 1), MAX_PAGE_SIZE));
        return MemberPageResponse.of(members.search(new AccountSearch(role, email, name), query));
    }

    @GetMapping("/{id}")
    public MemberResponse get(@PathVariable Long id) {
        return MemberResponse.of(members.find(id));
    }

    @PostMapping
    public ResponseEntity<MemberResponse> createAdmin(@Valid @RequestBody AdminCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(MemberResponse.of(members.createAdmin(request.toNewAdmin())));
    }

    @PatchMapping("/{id}/role")
    public MemberResponse changeRole(@PathVariable Long id, @Valid @RequestBody RoleRequest request,
                                     Authentication authentication) {
        return MemberResponse.of(members.changeRole(CurrentAccount.id(authentication), id, request.role()));
    }

    @PutMapping("/{id}")
    public MemberResponse update(@PathVariable Long id, @Valid @RequestBody AdminUserRequest request,
                                 Authentication authentication) {
        return MemberResponse.of(members.update(CurrentAccount.id(authentication), id, request.toChanges()));
    }

    @DeleteMapping("/{id}")
    public MessageResponse delete(@PathVariable Long id, Authentication authentication) {
        members.delete(CurrentAccount.id(authentication), id);
        return new MessageResponse("Utilisateur supprimé avec succès.");
    }
}

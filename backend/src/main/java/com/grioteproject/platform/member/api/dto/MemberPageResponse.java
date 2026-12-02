package com.grioteproject.platform.member.api.dto;

import com.grioteproject.platform.member.application.MemberView;
import com.grioteproject.platform.shared.paging.Paged;

import java.util.List;

/** The back-office user list: pages are numbered from 1 here, as the frontend sends them. */
public record MemberPageResponse(List<MemberResponse> users, long totalUsers, int totalPages, int currentPage) {

    public static MemberPageResponse of(Paged<MemberView> page) {
        return new MemberPageResponse(page.items().stream().map(MemberResponse::of).toList(),
                page.total(), page.totalPages(), page.page() + 1);
    }
}

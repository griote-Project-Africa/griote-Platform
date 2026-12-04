package com.grioteproject.platform.member.application;

/** What the public may do with a verified author: read their profile and write to them. */
public interface AuthorService {

    /** The public profile of a verified author; anyone else does not exist as an author. */
    MemberView find(Long authorId);

    /** A signed-in member writes to an author who accepts it, within the limits that protect authors from harassment. */
    void contact(Long senderId, Long authorId, String message);
}

package com.grioteproject.platform.shared.publication;

/**
 * Who is looking, for the rules that depend on it: visitors see what is published, authors also
 * see their own work in any state, admins see everything. Built by the API from the access token.
 */
public record Viewer(Long accountId, boolean admin) {

    public static Viewer anonymous() {
        return new Viewer(null, false);
    }

    public boolean isOwner(Long ownerId) {
        return accountId != null && accountId.equals(ownerId);
    }

    public boolean canSee(Long ownerId, Reviewed review) {
        return admin || review.isPublished() || isOwner(ownerId);
    }

    public boolean canEdit(Long ownerId) {
        return admin || isOwner(ownerId);
    }
}

package com.grioteproject.platform.depot.application;

/** The review of a depot: the author submits, an admin decides. */
public interface DepotReviewService {

    /** Author only: a draft or rejected depot goes to review. */
    DepotView submit(Long requesterId, Long id);

    /** Publishes the depot and tells its author. */
    DepotView approve(Long id);

    /** Sends it back with a reason, and tells its author. */
    DepotView reject(Long id, String reason);

    DepotView archive(Long id);

    DepotView unarchive(Long id);
}

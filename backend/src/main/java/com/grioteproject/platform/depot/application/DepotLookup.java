package com.grioteproject.platform.depot.application;

import com.grioteproject.platform.depot.domain.model.Depot;
import com.grioteproject.platform.depot.domain.port.DepotStore;
import com.grioteproject.platform.shared.exception.ForbiddenException;
import com.grioteproject.platform.shared.exception.NotFoundException;
import com.grioteproject.platform.shared.publication.Viewer;

/** Loading a depot for someone, with the rule that decides whether they may: written once for the three services. */
final class DepotLookup {

    private final DepotStore depots;

    DepotLookup(DepotStore depots) {
        this.depots = depots;
    }

    Depot required(Long id) {
        return depots.findById(id).orElseThrow(() -> new NotFoundException("Dépôt", "id", id));
    }

    /** What an outsider may not see does not exist for them: not found, never forbidden. */
    Depot visibleTo(Viewer viewer, Long id) {
        Depot depot = required(id);
        if (!viewer.canSee(depot.getOwnerId(), depot.getReview())) throw new NotFoundException("Dépôt", "id", id);
        return depot;
    }

    Depot editableBy(Viewer viewer, Long id) {
        Depot depot = visibleTo(viewer, id);
        if (!viewer.canEdit(depot.getOwnerId())) throw new ForbiddenException("Vous ne pouvez pas modifier ce dépôt.");
        return depot;
    }
}

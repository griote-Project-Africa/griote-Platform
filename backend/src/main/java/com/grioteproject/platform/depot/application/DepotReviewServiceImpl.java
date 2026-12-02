package com.grioteproject.platform.depot.application;

import com.grioteproject.platform.account.application.AccountDirectory;
import com.grioteproject.platform.account.application.AuthorRecognition;
import com.grioteproject.platform.depot.domain.model.Depot;
import com.grioteproject.platform.depot.domain.port.DepotStore;
import com.grioteproject.platform.depot.domain.port.ProofStore;
import com.grioteproject.platform.mail.domain.Mailer;
import com.grioteproject.platform.mail.domain.ReviewDecisionEmail;
import com.grioteproject.platform.shared.publication.Reviewed;
import com.grioteproject.platform.shared.publication.Viewer;
import com.grioteproject.platform.taxonomy.application.TaxonomyService;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.function.UnaryOperator;

public class DepotReviewServiceImpl implements DepotReviewService {
    private final DepotStore depots;
    private final AccountDirectory accounts;
    private final AuthorRecognition authors;
    private final Mailer mail;
    private final Clock clock;
    private final DepotLookup lookup;
    private final DepotViews views;
    private final ReviewReadiness readiness;

    public DepotReviewServiceImpl(DepotStore depots, TaxonomyService taxonomy, AccountDirectory accounts,
                                  AuthorRecognition authors, ProofStore proofs, Mailer mail, Clock clock) {
        this.depots = depots;
        this.accounts = accounts;
        this.authors = authors;
        this.mail = mail;
        this.clock = clock;
        this.lookup = new DepotLookup(depots);
        this.views = new DepotViews(taxonomy);
        this.readiness = new ReviewReadiness(accounts, proofs);
    }

    @Override
    public List<String> listMissingForReview(Viewer viewer, Long id) {
        return readiness.missing(lookup.editableBy(viewer, id));
    }

    @Override
    public DepotView submit(Long requesterId, Long id) {
        Depot depot = lookup.required(id);
        return move(depot, review -> {
            Reviewed submitted = review.submit(depot.getOwnerId(), requesterId);
            readiness.require(depot);
            return submitted;
        });
    }

    @Override
    public DepotView approve(Long id) {
        Depot depot = lookup.required(id);
        DepotView moved = move(depot, review -> review.approve(clock.instant()));
        // The first accepted thesis is what turns a member into a verified author.
        authors.recognise(depot.getOwnerId());
        notifyOwner(depot, true, null);
        return moved;
    }

    @Override
    public DepotView reject(Long id, String reason) {
        Depot depot = lookup.required(id);
        DepotView moved = move(depot, review -> review.reject(reason));
        notifyOwner(depot, false, depot.getReview().rejectionReason());
        return moved;
    }

    @Override
    public DepotView archive(Long id) {
        return move(lookup.required(id), Reviewed::archive);
    }

    @Override
    public DepotView unarchive(Long id) {
        return move(lookup.required(id), Reviewed::unarchive);
    }

    private DepotView move(Depot depot, UnaryOperator<Reviewed> transition) {
        depot.setReview(transition.apply(depot.getReview()));
        depot.setUpdatedAt(Instant.now());
        return views.of(depots.save(depot));
    }

    private void notifyOwner(Depot depot, boolean approved, String reason) {
        accounts.find(depot.getOwnerId()).ifPresent(owner -> mail.send(new ReviewDecisionEmail(owner.email(),
                owner.firstName(), "dépôt", depot.getTitle(), approved, reason, "/depots/" + depot.getId())));
    }
}

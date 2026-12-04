package com.grioteproject.platform.depot.infra.persistence;

import com.grioteproject.platform.account.domain.model.Account;
import com.grioteproject.platform.account.domain.port.AccountStore;
import com.grioteproject.platform.depot.domain.model.Depot;
import com.grioteproject.platform.depot.domain.model.DepotProof;
import com.grioteproject.platform.depot.domain.model.ProofKind;
import com.grioteproject.platform.depot.domain.model.Verification;
import com.grioteproject.platform.depot.domain.port.DepotStore;
import com.grioteproject.platform.depot.domain.port.ProofStore;
import com.grioteproject.platform.shared.publication.ReviewStatus;
import com.grioteproject.platform.shared.publication.Reviewed;
import com.grioteproject.platform.support.PostgresIT;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
class JdbcProofStoreIT extends PostgresIT {

    @Autowired
    private ProofStore proofs;
    @Autowired
    private DepotStore depots;
    @Autowired
    private AccountStore accounts;

    private Long depot(String email, String title) {
        Long owner = accounts.save(Account.builder().email(email).passwordHash("x").firstName("A").lastName("B").build()).getId();
        return depots.save(Depot.builder().ownerId(owner).title(title).slug(title.toLowerCase()).tagIds(new ArrayList<>()).build()).getId();
    }

    private DepotProof proof(Long depot, ProofKind kind, String name, Instant at) {
        return DepotProof.builder().depotId(depot).kind(kind).storageKey("key-" + name).filename(name)
                .fileType("application/pdf").fileSize(12L).createdAt(at).build();
    }

    @Test
    @DisplayName("a proof round-trips through every column and is listed in the order it was given")
    void roundTrip() {
        Long depot = depot("proofs@example.com", "Mémoire");
        Instant first = Instant.parse("2026-05-01T10:00:00Z");
        DepotProof cni = proofs.add(proof(depot, ProofKind.IDENTITY, "cni.pdf", first));
        proofs.add(proof(depot, ProofKind.WORK, "pv.pdf", first.plusSeconds(60)));

        DepotProof read = proofs.find(depot, cni.getId()).orElseThrow();

        assertThat(read).usingRecursiveComparison().isEqualTo(cni);
        assertThat(proofs.findByDepot(depot)).extracting(DepotProof::getFilename).containsExactly("cni.pdf", "pv.pdf");
    }

    @Test
    @DisplayName("a proof is only found through its own depot, and removing it leaves the others")
    void scopedToItsDepot() {
        Long one = depot("one@example.com", "Un");
        Long two = depot("two@example.com", "Deux");
        DepotProof mine = proofs.add(proof(one, ProofKind.IDENTITY, "a.pdf", Instant.now()));
        proofs.add(proof(one, ProofKind.WORK, "b.pdf", Instant.now()));

        assertThat(proofs.find(two, mine.getId())).isEmpty();
        proofs.remove(mine.getId());

        assertThat(proofs.findByDepot(one)).extracting(DepotProof::getFilename).containsExactly("b.pdf");
        assertThat(proofs.findByDepot(two)).isEmpty();
    }

    @Test
    @DisplayName("deleting a depot deletes its proofs rows")
    void followsTheDepot() {
        Long depot = depot("gone@example.com", "Disparu");
        proofs.add(proof(depot, ProofKind.ENROLMENT, "carte.pdf", Instant.now()));

        depots.delete(depot);

        assertThat(proofs.findByDepot(depot)).isEmpty();
    }

    @Test
    @DisplayName("only depots whose review ended before the cutoff are listed: not the pending, the completing nor the recent ones")
    void findsTheDepotsToPurge() {
        Instant decided = Instant.parse("2026-01-10T10:00:00Z");
        Instant cutoff = Instant.parse("2026-02-01T00:00:00Z");
        Long old = decidedDepot("old@example.com", "Ancien", ReviewStatus.PUBLISHED, decided);
        Long refused = decidedDepot("refused@example.com", "Refusé", ReviewStatus.REJECTED, decided);
        Long recent = decidedDepot("recent@example.com", "Récent", ReviewStatus.PUBLISHED, cutoff.plusSeconds(1));
        Long completing = decidedDepot("completing@example.com", "A compléter", ReviewStatus.CHANGES_REQUESTED, decided);
        Long pending = decidedDepot("pending@example.com", "En attente", ReviewStatus.PENDING, decided);
        for (Long id : new Long[]{old, refused, recent, completing, pending}) {
            proofs.add(proof(id, ProofKind.IDENTITY, "cni.pdf", Instant.now()));
            proofs.add(proof(id, ProofKind.WORK, "pv.pdf", Instant.now()));
        }

        assertThat(proofs.findDepotsDecidedBefore(cutoff)).containsExactly(old, refused);
    }

    private Long decidedDepot(String email, String title, ReviewStatus status, Instant reviewedAt) {
        Long id = depot(email, title);
        Depot depot = depots.findById(id).orElseThrow();
        depot.setReview(new Reviewed(status, null, null));
        depot.setVerification(new Verification(null, reviewedAt, true, true, true));
        depots.save(depot);
        return id;
    }
}

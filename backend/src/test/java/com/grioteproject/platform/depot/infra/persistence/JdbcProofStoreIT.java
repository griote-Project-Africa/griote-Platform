package com.grioteproject.platform.depot.infra.persistence;

import com.grioteproject.platform.account.domain.model.Account;
import com.grioteproject.platform.account.domain.port.AccountStore;
import com.grioteproject.platform.depot.domain.model.Depot;
import com.grioteproject.platform.depot.domain.model.DepotProof;
import com.grioteproject.platform.depot.domain.model.ProofKind;
import com.grioteproject.platform.depot.domain.port.DepotStore;
import com.grioteproject.platform.depot.domain.port.ProofStore;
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
}

package com.grioteproject.platform.depot.infra.persistence;

import com.grioteproject.platform.depot.domain.model.DepotProof;
import com.grioteproject.platform.depot.domain.model.ProofKind;
import com.grioteproject.platform.depot.domain.port.ProofStore;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static com.grioteproject.platform.shared.persistence.JdbcValues.at;
import static com.grioteproject.platform.shared.persistence.JdbcValues.enumOf;
import static com.grioteproject.platform.shared.persistence.JdbcValues.instant;
import static com.grioteproject.platform.shared.persistence.JdbcValues.longOrNull;
import static com.grioteproject.platform.shared.persistence.JdbcValues.name;

@Component
class JdbcProofStore implements ProofStore {

    private static final String COLUMNS = "id, depot_id, kind, storage_key, filename, file_type, file_size, created_at";

    private static final RowMapper<DepotProof> ROW = (row, number) -> DepotProof.builder()
            .id(row.getLong("id"))
            .depotId(row.getLong("depot_id"))
            .kind(enumOf(row, "kind", ProofKind.class))
            .storageKey(row.getString("storage_key"))
            .filename(row.getString("filename"))
            .fileType(row.getString("file_type"))
            .fileSize(longOrNull(row, "file_size"))
            .createdAt(instant(row, "created_at"))
            .build();

    private final JdbcClient jdbc;

    JdbcProofStore(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public DepotProof add(DepotProof proof) {
        Long id = jdbc.sql("""
                INSERT INTO depot_proofs (depot_id, kind, storage_key, filename, file_type, file_size, created_at)
                VALUES (:depot, :kind, :key, :filename, :type, :size, :createdAt)
                RETURNING id""")
                .param("depot", proof.getDepotId()).param("kind", name(proof.getKind()))
                .param("key", proof.getStorageKey()).param("filename", proof.getFilename())
                .param("type", proof.getFileType()).param("size", proof.getFileSize())
                .param("createdAt", at(proof.getCreatedAt()))
                .query(Long.class).single();
        return proof.toBuilder().id(id).build();
    }

    @Override
    public List<DepotProof> findByDepot(Long depotId) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM depot_proofs WHERE depot_id = :depot ORDER BY created_at, id")
                .param("depot", depotId).query(ROW).list();
    }

    @Override
    public Optional<DepotProof> find(Long depotId, Long proofId) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM depot_proofs WHERE id = :id AND depot_id = :depot")
                .param("id", proofId).param("depot", depotId).query(ROW).optional();
    }

    @Override
    public void remove(Long proofId) {
        jdbc.sql("DELETE FROM depot_proofs WHERE id = :id").param("id", proofId).update();
    }

    @Override
    public List<Long> findDepotsDecidedBefore(Instant cutoff) {
        return jdbc.sql("""
                SELECT DISTINCT p.depot_id
                FROM depot_proofs p JOIN depots d ON d.id = p.depot_id
                WHERE d.reviewed_at < :cutoff AND d.status IN ('PUBLISHED', 'REJECTED', 'ARCHIVED')
                ORDER BY p.depot_id""")
                .param("cutoff", at(cutoff)).query(Long.class).list();
    }
}

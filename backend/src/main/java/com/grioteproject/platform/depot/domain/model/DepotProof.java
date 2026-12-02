package com.grioteproject.platform.depot.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/** One proof file of a depot. Its bytes sit in the private bucket under {@code storageKey}. */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class DepotProof {

    private Long id;

    private Long depotId;

    private ProofKind kind;

    private String storageKey;

    private String filename;

    private String fileType;

    private Long fileSize;

    @Builder.Default
    private Instant createdAt = Instant.now();
}

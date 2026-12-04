package com.grioteproject.platform.depot.api.dto;

import com.grioteproject.platform.depot.domain.model.DepotProof;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

/** A proof as its owner and the admins see it: never the key of the file in storage. */
public record ProofResponse(
        @JsonProperty("proof_id") Long proofId,
        String kind,
        String filename,
        @JsonProperty("file_type") String fileType,
        @JsonProperty("file_size") Long fileSize,
        @JsonProperty("created_at") Instant createdAt) {

    public static ProofResponse of(DepotProof proof) {
        return new ProofResponse(proof.getId(), proof.getKind().name(), proof.getFilename(), proof.getFileType(),
                proof.getFileSize(), proof.getCreatedAt());
    }
}

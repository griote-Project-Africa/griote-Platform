package com.grioteproject.platform.storage.domain;

import java.util.Optional;

/**
 * Object storage for files that must never be public: identity papers and other proofs. It has
 * the shape of {@link StorageService} but is a separate type with a bucket of its own, so a key
 * kept here cannot be served by {@code /api/files}, which only reads the public one.
 */
public interface PrivateStorage {

    String store(String originalName, byte[] content, String contentType);

    Optional<StorageService.StoredObject> read(String key);

    void delete(String key);
}

package com.grioteproject.platform.storage.infra;

import com.grioteproject.platform.storage.domain.StorageService.StoredObject;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.MinIOContainer;
import org.testcontainers.utility.DockerImageName;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class MinioPrivateStorageIT {

    private static final MinIOContainer MINIO = new MinIOContainer(
            DockerImageName.parse("pgsty/minio:RELEASE.2026-06-18T00-00-00Z").asCompatibleSubstituteFor("minio/minio"));

    private static MinioStorageService publicFiles;
    private static MinioPrivateStorage privateFiles;

    @BeforeAll
    static void start() {
        MINIO.start();
        publicFiles = new MinioStorageService(MINIO.getS3URL(), MINIO.getUserName(), MINIO.getPassword(), "griote-test");
        publicFiles.ensureBucket();
        privateFiles = new MinioPrivateStorage(MINIO.getS3URL(), MINIO.getUserName(), MINIO.getPassword(), "griote-private-test");
        privateFiles.ensureBucket();
    }

    @AfterAll
    static void stop() {
        MINIO.stop();
    }

    @Test
    @DisplayName("a proof round-trips through the private bucket, and is not readable from the public one")
    void aProofStaysPrivate() throws Exception {
        byte[] content = "carte nationale d'identité".getBytes(StandardCharsets.UTF_8);

        String key = privateFiles.store("CNI.PDF", content, "application/pdf");
        Optional<StoredObject> stored = privateFiles.read(key);

        assertThat(stored).isPresent();
        try (var stream = stored.get().content()) {
            assertThat(stream.readAllBytes()).isEqualTo(content);
        }
        assertThat(publicFiles.read(key)).as("the public bucket, served by /api/files, must not know it").isEmpty();

        privateFiles.delete(key);
        assertThat(privateFiles.read(key)).isEmpty();
    }
}

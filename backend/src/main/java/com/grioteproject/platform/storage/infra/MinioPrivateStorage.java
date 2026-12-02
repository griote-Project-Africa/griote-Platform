package com.grioteproject.platform.storage.infra;

import com.grioteproject.platform.storage.domain.PrivateStorage;
import com.grioteproject.platform.storage.domain.StorageService;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** The same MinIO server as the public files, in a bucket of its own that no route exposes. */
@Component
public class MinioPrivateStorage implements PrivateStorage {

    private final MinioStorageService bucket;

    public MinioPrivateStorage(@Value("${app.minio.url}") String url,
                               @Value("${app.minio.access-key}") String accessKey,
                               @Value("${app.minio.secret-key}") String secretKey,
                               @Value("${app.minio.private-bucket}") String privateBucket) {
        this.bucket = new MinioStorageService(url, accessKey, secretKey, privateBucket);
    }

    @PostConstruct
    void ensureBucket() {
        bucket.ensureBucket();
    }

    @Override
    public String store(String originalName, byte[] content, String contentType) {
        return bucket.store(originalName, content, contentType);
    }

    @Override
    public Optional<StorageService.StoredObject> read(String key) {
        return bucket.read(key);
    }

    @Override
    public void delete(String key) {
        bucket.delete(key);
    }
}

package com.example.dms.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.Path;

public interface StorageService {

    StoreResult store(MultipartFile file, Long userId);

    Path load(String filename, Long userId);

    Resource loadAsResource(String filename, Long userId);

    void delete(String filename, Long userId);

    public static class StoreResult {
        private String storageName;
        private String fileHash;
        private Long size;

        public StoreResult(String storageName, String fileHash, Long size) {
            this.storageName = storageName;
            this.fileHash = fileHash;
            this.size = size;
        }

        public String getStorageName() {
            return storageName;
        }

        public String getFileHash() {
            return fileHash;
        }

        public Long getSize() {
            return size;
        }
    }
}

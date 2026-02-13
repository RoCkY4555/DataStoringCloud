package com.example.dms.service.impl;

import com.example.dms.config.StorageProperties;
import com.example.dms.exception.StorageException;
import com.example.dms.service.StorageService;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.util.DigestUtils;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;
import java.util.Arrays;
import java.util.List;

@Service
public class StorageServiceImpl implements StorageService {

    private final Path rootLocation;
    private final List<String> allowedMimeTypes = Arrays.asList(
            "application/pdf", "image/png", "image/jpeg", "text/plain", "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document");
    private final List<String> blockedExtensions = Arrays.asList(".exe", ".sh", ".bat", ".cmd", ".js", ".jsp");

    public StorageServiceImpl(StorageProperties properties) {
        if (properties.getRoot().trim().length() == 0) {
            throw new StorageException("File upload location can not be empty.");
        }
        this.rootLocation = Paths.get(properties.getRoot());
        try {
            Files.createDirectories(this.rootLocation);
        } catch (IOException e) {
            throw new StorageException("Could not initialize storage", e);
        }
    }

    @Override
    public StoreResult store(MultipartFile file, Long userId) {
        try {
            if (file.isEmpty()) {
                throw new StorageException("Failed to store empty file.");
            }
            if (!allowedMimeTypes.contains(file.getContentType())) {
                throw new StorageException("Invalid file type: " + file.getContentType());
            }

            String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
            if (originalFilename.contains("..")) {
                // Security Check
                throw new StorageException(
                        "Cannot store file with relative path outside current directory " + originalFilename);
            }

            // Check extension
            String extension = "";
            int i = originalFilename.lastIndexOf('.');
            if (i > 0) {
                extension = originalFilename.substring(i);
            }
            if (blockedExtensions.contains(extension.toLowerCase())) {
                throw new StorageException("File extension not allowed: " + extension);
            }

            // Calculate Hash
            String fileHash = calculateHash(file);

            // Ensure User Directory exists
            Path userDir = this.rootLocation.resolve(String.valueOf(userId));
            if (!Files.exists(userDir)) {
                Files.createDirectories(userDir);
            }

            // Generate unique internal name
            String internalName = UUID.randomUUID().toString() + extension;
            Path destinationFile = userDir.resolve(Paths.get(internalName)).normalize().toAbsolutePath();

            if (!destinationFile.getParent().equals(userDir.toAbsolutePath())) {
                // Security Check
                throw new StorageException("Cannot store file outside current directory.");
            }

            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, destinationFile, StandardCopyOption.REPLACE_EXISTING);
            }

            return new StoreResult(internalName, fileHash, file.getSize());

        } catch (IOException e) {
            throw new StorageException("Failed to store file.", e);
        }
    }

    @Override
    public Path load(String filename, Long userId) {
        return rootLocation.resolve(String.valueOf(userId)).resolve(filename);
    }

    @Override
    public Resource loadAsResource(String filename, Long userId) {
        try {
            Path file = load(filename, userId);
            Resource resource = new UrlResource(file.toUri());
            if (resource.exists() || resource.isReadable()) {
                return resource;
            } else {
                throw new StorageException("Could not read file: " + filename);
            }
        } catch (MalformedURLException e) {
            throw new StorageException("Could not read file: " + filename, e);
        }
    }

    @Override
    public void delete(String filename, Long userId) {
        try {
            Path file = load(filename, userId);
            Files.deleteIfExists(file);
        } catch (IOException e) {
            throw new StorageException("Could not delete file: " + filename, e);
        }
    }

    private String calculateHash(MultipartFile file) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(file.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1)
                    hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException | IOException e) {
            throw new StorageException("Failed to calculate file hash", e);
        }
    }
}

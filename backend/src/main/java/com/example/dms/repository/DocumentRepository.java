package com.example.dms.repository;

import com.example.dms.domain.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {
    List<Document> findByOwnerIdAndIsDeletedFalse(Long ownerId);

    List<Document> findByFolderIdAndIsDeletedFalse(Long folderId);

    List<Document> findByOwnerIdAndFolderIsNullAndIsDeletedFalse(Long ownerId);

    Optional<Document> findByIdAndOwnerId(Long id, Long ownerId);

    Optional<Document> findByFileHashAndOwnerId(String fileHash, Long ownerId);
}

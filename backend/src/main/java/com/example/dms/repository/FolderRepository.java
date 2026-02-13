package com.example.dms.repository;

import com.example.dms.domain.Folder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FolderRepository extends JpaRepository<Folder, Long> {
    List<Folder> findByOwnerIdAndParentFolderId(Long ownerId, Long parentFolderId);

    List<Folder> findByOwnerIdAndParentFolderIsNull(Long ownerId);

    Optional<Folder> findByIdAndOwnerId(Long id, Long ownerId);
}

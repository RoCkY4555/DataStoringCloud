package com.example.dms.service.impl;

import com.example.dms.domain.AuditLog;
import com.example.dms.domain.Folder;
import com.example.dms.domain.User;
import com.example.dms.exception.ResourceNotFoundException;
import com.example.dms.repository.AuditLogRepository;
import com.example.dms.repository.FolderRepository;
import com.example.dms.repository.UserRepository;
import com.example.dms.service.FolderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FolderServiceImpl implements FolderService {

    @Autowired
    private FolderRepository folderRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Override
    @Transactional
    public Folder createFolder(String name, Long parentId, String username) {
        User user = getUserByUsername(username);
        Folder parent = null;
        if (parentId != null) {
            parent = folderRepository.findById(parentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Parent folder not found"));
            validateOwnership(parent, user);
        }

        Folder folder = new Folder();
        folder.setName(name);
        folder.setOwner(user);
        folder.setParentFolder(parent);
        folder.setCreatedAt(LocalDateTime.now());
        folder.setUpdatedAt(LocalDateTime.now());

        Folder savedFolder = folderRepository.save(folder);

        AuditLog log = new AuditLog();
        log.setUserId(user.getId());
        log.setUsername(user.getUsername());
        log.setAction(AuditLog.Action.CREATE_FOLDER);
        log.setResourceType("FOLDER");
        log.setResourceId(savedFolder.getId());
        log.setDetails(savedFolder.getName());
        log.setTimestamp(LocalDateTime.now());
        auditLogRepository.save(log);

        return savedFolder;
    }

    @Override
    public List<Folder> getSubFolders(Long parentId, String username) {
        User user = getUserByUsername(username);
        Folder parent = folderRepository.findById(parentId)
                .orElseThrow(() -> new ResourceNotFoundException("Folder not found"));
        validateOwnership(parent, user);
        return folderRepository.findByOwnerIdAndParentFolderId(user.getId(), parentId);
    }

    @Override
    public List<Folder> getRootFolders(String username) {
        User user = getUserByUsername(username);
        return folderRepository.findByOwnerIdAndParentFolderIsNull(user.getId());
    }

    @Override
    public Folder getFolder(Long folderId, String username) {
        User user = getUserByUsername(username);
        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new ResourceNotFoundException("Folder not found"));
        validateOwnership(folder, user);
        return folder;
    }

    private User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private void validateOwnership(Folder folder, User user) {
        if (!folder.getOwner().getId().equals(user.getId())) {
            throw new AccessDeniedException("You do not have permission to access this folder");
        }
    }
}

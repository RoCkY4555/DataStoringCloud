package com.example.dms.service;

import com.example.dms.domain.Folder;
import java.util.List;

public interface FolderService {
    Folder createFolder(String name, Long parentId, String username);

    List<Folder> getSubFolders(Long parentId, String username);

    List<Folder> getRootFolders(String username);

    Folder getFolder(Long folderId, String username);
}

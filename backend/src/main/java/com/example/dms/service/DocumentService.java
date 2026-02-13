package com.example.dms.service;

import com.example.dms.domain.Document;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface DocumentService {
    Document uploadDocument(MultipartFile file, Long folderId, String username);

    Resource downloadDocument(Long documentId, String username);

    Resource downloadDocumentVersion(Long versionId, String username);

    void deleteDocument(Long documentId, String username);

    List<Document> getDocuments(Long folderId, String username);

    List<Document> getRootDocuments(String username);
}

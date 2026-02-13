package com.example.dms.controller;

import com.example.dms.domain.Folder;
import com.example.dms.service.FolderService;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/folders")
public class FolderController {

    @Autowired
    private FolderService folderService;

    @PostMapping
    public ResponseEntity<Folder> createFolder(@RequestBody FolderRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        Folder folder = folderService.createFolder(request.getName(), request.getParentId(), userDetails.getUsername());
        return ResponseEntity.ok(folder);
    }

    @GetMapping
    public ResponseEntity<List<Folder>> listFolders(@RequestParam(value = "parentId", required = false) Long parentId,
            @AuthenticationPrincipal UserDetails userDetails) {
        if (parentId != null) {
            return ResponseEntity.ok(folderService.getSubFolders(parentId, userDetails.getUsername()));
        } else {
            return ResponseEntity.ok(folderService.getRootFolders(userDetails.getUsername()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Folder> getFolder(@PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(folderService.getFolder(id, userDetails.getUsername()));
    }

    @Data
    public static class FolderRequest {
        private String name;
        private Long parentId;
    }
}

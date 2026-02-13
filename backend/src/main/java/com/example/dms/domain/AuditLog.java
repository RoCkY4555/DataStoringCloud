package com.example.dms.domain;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
@Data
@NoArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId; // Store ID to keep log even if user deleted, or use ManyToOne

    private String username; // Snapshot of username

    @Enumerated(EnumType.STRING)
    private Action action;

    private String resourceType; // DOCUMENT, FOLDER, USER

    private Long resourceId;

    private String details; // Extra info like IP, filename

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime timestamp;

    public enum Action {
        LOGIN,
        REGISTER,
        UPLOAD,
        DOWNLOAD,
        DELETE,
        CREATE_FOLDER,
        DELETE_FOLDER,
        ACCESS_DENIED
    }
}

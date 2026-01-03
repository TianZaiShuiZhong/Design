package com.example.blog.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "shared_files")
public class SharedFile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fileName;

    @Column(nullable = false)
    private String filePath; // Path on disk

    @Column(unique = true, nullable = false, length = 6)
    private String code; // 6-digit code

    private LocalDateTime createdAt;

    private LocalDateTime expiresAt;

    private Integer downloadLimit; // -1 for unlimited

    private Integer downloadCount;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        downloadCount = 0;
    }
}

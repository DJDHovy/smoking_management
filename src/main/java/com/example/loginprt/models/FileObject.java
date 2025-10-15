package com.example.loginprt.models;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
@Entity
@Table(name = "files")
public class FileObject {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // FK → users.id
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_user_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_files_user"))
    private User owner;

    @Column(name = "object_key", nullable = false, length = 512)
    private String objectKey;

    @Column(name = "provider", nullable = false, length = 16)
    private String provider; // MINIO / S3 / LOCAL

    @Column(name = "bucket", nullable = false, length = 128)
    private String bucket;

    @Column(name = "original_name")
    private String originalName;

    @Column(name = "content_type")
    private String contentType;

    @Column(name = "size_bytes")
    private Long sizeBytes;

    @Column(name = "sha256_hex", length = 64)
    private String sha256Hex;

    @Column(name = "width_px")
    private Integer widthPx;

    @Column(name = "height_px")
    private Integer heightPx;

    @Column(name = "taken_at")
    private LocalDateTime takenAt;

    @Column(name = "is_public", nullable = false)
    private Boolean isPublic = false;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
}

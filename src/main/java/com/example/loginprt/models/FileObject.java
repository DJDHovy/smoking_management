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

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_user_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_files_user"))
    private User owner;

    @Column(name = "object_key", nullable = false, length = 512)
    private String objectKey;

    @Column(name = "provider", nullable = false, length = 16)
    private String provider;

    @Column(name = "bucket", nullable = false, length = 128)
    private String bucket;

    private String originalName;
    private String contentType;
    private Long sizeBytes;

    @Column(name = "sha256_hex", length = 64)
    private String sha256Hex;

    private Integer widthPx;
    private Integer heightPx;
    private LocalDateTime takenAt;

    // ✅ 오직 '이' 필드 한 줄에만 @Builder.Default + 초기값을 함께 둡니다.
    @Builder.Default
    @Column(name = "is_public", nullable = false)
    private Boolean isPublic = false;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    private LocalDateTime deletedAt;
}

package com.example.loginprt.controller;

import com.example.loginprt.models.FileObject;
import com.example.loginprt.models.User;
import com.example.loginprt.repository.FileObjectRepository;
import com.example.loginprt.repository.UserRepository;
import com.example.loginprt.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import java.net.URL;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
@ConditionalOnProperty(value = "app.s3.enabled", havingValue = "true")
@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final UserRepository userRepository;
    private final FileObjectRepository fileRepo;

    private final S3Client s3;
    private final S3Presigner presigner;

    @Value("${s3.bucket}")
    private String bucket;

    @Value("${s3.path-style:true}")
    private boolean pathStyle;

    // ---------------------------
    // 1) presigned PUT URL 발급
    // ---------------------------
    @PostMapping("/presign")
    public ResponseEntity<?> presign(@RequestBody Map<String, Object> body) {
        Long userId = ensureLoginAndGetUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("사용자 없음"));

        String originalName = (String) body.getOrDefault("originalName", "upload.bin");
        String contentType = (String) body.getOrDefault("contentType", "application/octet-stream");

        String key = buildObjectKey(user.getId(), originalName);

        PutObjectRequest putReq = PutObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .contentType(contentType)
                .build();

        PutObjectPresignRequest presignReq = PutObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(10))
                .putObjectRequest(putReq)
                .build();

        URL uploadUrl = presigner.presignPutObject(presignReq).url();

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("uploadUrl", uploadUrl.toString());
        res.put("objectKey", key);
        res.put("bucket", bucket);
        res.put("provider", "S3"); // 또는 MINIO
        return ResponseEntity.ok(res);
    }

    // ---------------------------
    // 2) 업로드 후 DB 저장(확인)
    // ---------------------------
    @PostMapping("/confirm")
    public ResponseEntity<?> confirm(@RequestBody Map<String, Object> body) {
        Long userId = ensureLoginAndGetUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("사용자 없음"));

        String objectKey = (String) body.get("objectKey");
        if (objectKey == null || objectKey.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "objectKey 필요"));
        }

        // (선택) S3에 실제로 존재하는지 확인
        try {
            s3.headObject(HeadObjectRequest.builder().bucket(bucket).key(objectKey).build());
        } catch (NoSuchKeyException e) {
            return ResponseEntity.status(404).body(Map.of("message", "S3 객체가 존재하지 않습니다."));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("message", "S3 확인 실패", "error", e.getMessage()));
        }

        String originalName = (String) body.get("originalName");
        String contentType = (String) body.get("contentType");
        Long sizeBytes = toLong(body.get("sizeBytes"));
        String sha256Hex = (String) body.get("sha256Hex");
        Integer widthPx = toInt(body.get("widthPx"));
        Integer heightPx = toInt(body.get("heightPx"));
        LocalDateTime takenAt = parseDateTime((String) body.getOrDefault("takenAt", null));
        Boolean isPublic = toBool(body.get("isPublic"));

        FileObject fo = FileObject.builder()
                .owner(user)
                .bucket(bucket)
                .provider("S3")
                .objectKey(objectKey)
                .originalName(originalName)
                .contentType(contentType)
                .sizeBytes(sizeBytes)
                .sha256Hex(sha256Hex)
                .widthPx(widthPx)
                .heightPx(heightPx)
                .takenAt(takenAt)
                .isPublic(Boolean.TRUE.equals(isPublic))
                .build();

        fo = fileRepo.save(fo);
        return ResponseEntity.ok(Map.of(
                "id", fo.getId(),
                "objectKey", fo.getObjectKey(),
                "bucket", fo.getBucket(),
                "provider", fo.getProvider()
        ));
    }

    // ---------------------------
    // 3) 인증 정보에서 사용자 ID 추출 (JWT 기반)
    // ---------------------------
    private Long ensureLoginAndGetUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) throw new Unauthorized();

        Object principal = auth.getPrincipal();

        if (principal instanceof UserPrincipal up) {
            Long id = up.getId();
            if (id != null) return id;
            return userRepository.findByEmail(up.getUsername())
                    .map(User::getId).orElseThrow(Unauthorized::new);
        }

        if (principal instanceof UserDetails ud) {
            return userRepository.findByEmail(ud.getUsername())
                    .map(User::getId).orElseThrow(Unauthorized::new);
        }

        if (principal instanceof String username) {
            return userRepository.findByEmail(username)
                    .map(User::getId).orElseThrow(Unauthorized::new);
        }

        throw new Unauthorized();
    }

    private static class Unauthorized extends RuntimeException {}

    @ExceptionHandler(Unauthorized.class)
    public ResponseEntity<?> handle401() {
        return ResponseEntity.status(401).body(Map.of("authenticated", false, "message", "JWT 인증 필요"));
    }

    // ---------------------------
    // 4) 유틸
    // ---------------------------
    private static String buildObjectKey(Long userId, String originalName) {
        String safeName = originalName == null ? "upload.bin" : originalName.replaceAll("[^a-zA-Z0-9._-]", "_");
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String uuid = UUID.randomUUID().toString().replace("-", "");
        return "photos/%d/%s/%s-%s".formatted(userId, date, uuid, safeName);
    }

    private static Long toLong(Object o) {
        if (o == null) return null;
        if (o instanceof Number n) return n.longValue();
        try { return Long.parseLong(o.toString()); } catch (Exception e) { return null; }
    }

    private static Integer toInt(Object o) {
        if (o == null) return null;
        if (o instanceof Number n) return n.intValue();
        try { return Integer.parseInt(o.toString()); } catch (Exception e) { return null; }
    }

    private static Boolean toBool(Object o) {
        if (o == null) return null;
        if (o instanceof Boolean b) return b;
        return Boolean.parseBoolean(o.toString());
    }

    private static LocalDateTime parseDateTime(String s) {
        if (s == null || s.isBlank()) return null;
        return LocalDateTime.parse(s); // ISO-8601 문자열 기대 (예: 2025-09-17T10:20:30)
    }
}

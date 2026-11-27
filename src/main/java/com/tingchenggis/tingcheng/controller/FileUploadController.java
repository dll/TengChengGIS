package com.tingchenggis.tingcheng.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
@CrossOrigin(origins = "*")
public class FileUploadController {

    private static final Logger logger = LoggerFactory.getLogger(FileUploadController.class);
    // 使用绝对路径，避免外部 Tomcat 部署时相对路径被解析到容器临时目录
    private static final Path UPLOAD_DIR = Paths.get(System.getProperty("user.dir"), "data", "uploads");

    @PostMapping("/photo")
    public ResponseEntity<Map<String, Object>> uploadPhoto(@RequestParam("file") MultipartFile file) {
        try {
            String ext = getExtension(file.getOriginalFilename());
            String filename = LocalDate.now() + "/" + UUID.randomUUID() + ext;
            Path target = UPLOAD_DIR.resolve(filename).toAbsolutePath();
            Files.createDirectories(target.getParent());
            try (java.io.InputStream in = file.getInputStream()) {
                Files.copy(in, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
            String url = "/api/upload/file/" + filename.replace("\\", "/");
            logger.info("Photo uploaded: {}", url);
            return ResponseEntity.ok(Map.of("success", true, "url", url));
        } catch (IOException e) {
            logger.error("Upload failed", e);
            return ResponseEntity.internalServerError().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/file/**")
    public ResponseEntity<?> getFile(jakarta.servlet.http.HttpServletRequest request) {
        try {
            // 去掉上下文路径（war 部署在 /tingchenggis 等子路径时 requestURI 会带前缀）
            String prefix = request.getContextPath() + "/api/upload/file/";
            String path = request.getRequestURI().substring(prefix.length());
            Path file = UPLOAD_DIR.resolve(path).normalize();
            if (!file.startsWith(UPLOAD_DIR.normalize())) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Invalid path"));
            }
            if (!Files.exists(file)) {
                return ResponseEntity.notFound().build();
            }
            byte[] data = Files.readAllBytes(file);
            String contentType = detectContentType(file.toString());
            return ResponseEntity.ok().header("Content-Type", contentType).body(data);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    private String getExtension(String name) {
        if (name == null) return ".png";
        int i = name.lastIndexOf('.');
        return i >= 0 ? name.substring(i) : ".png";
    }

    private String detectContentType(String name) {
        String lower = name.toLowerCase();
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".gif")) return "image/gif";
        if (lower.endsWith(".webp")) return "image/webp";
        if (lower.endsWith(".mp4")) return "video/mp4";
        if (lower.endsWith(".webm")) return "video/webm";
        return "application/octet-stream";
    }
}

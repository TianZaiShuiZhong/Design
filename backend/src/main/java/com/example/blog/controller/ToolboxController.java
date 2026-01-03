package com.example.blog.controller;

import com.example.blog.entity.SharedFile;
import com.example.blog.service.SharedFileService;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/toolbox")
@CrossOrigin(origins = "*")
public class ToolboxController {

    private final SharedFileService sharedFileService;

    public ToolboxController(SharedFileService sharedFileService) {
        this.sharedFileService = sharedFileService;
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file,
                                        @RequestParam(value = "hours", defaultValue = "24") int hours,
                                        @RequestParam(value = "limit", defaultValue = "-1") int limit) {
        try {
            SharedFile sharedFile = sharedFileService.uploadFile(file, hours, limit);
            Map<String, Object> response = new HashMap<>();
            response.put("code", sharedFile.getCode());
            response.put("expiresAt", sharedFile.getExpiresAt());
            response.put("downloadUrl", "/api/toolbox/download/" + sharedFile.getCode());
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body("Upload failed: " + e.getMessage());
        }
    }

    @GetMapping("/download/{code}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String code) {
        try {
            SharedFile sharedFile = sharedFileService.getFileByCode(code);
            Path path = Paths.get(sharedFile.getFilePath());
            Resource resource = new UrlResource(path.toUri());

            if (resource.exists() || resource.isReadable()) {
                sharedFileService.incrementDownloadCount(sharedFile);
                return ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + sharedFile.getFileName() + "\"")
                        .body(resource);
            } else {
                throw new RuntimeException("Could not read file: " + sharedFile.getFileName());
            }
        } catch (MalformedURLException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build(); // Or 404/403 based on error
        }
    }
    
    @GetMapping("/info/{code}")
    public ResponseEntity<?> getFileInfo(@PathVariable String code) {
         try {
            SharedFile sharedFile = sharedFileService.getFileByCode(code);
            return ResponseEntity.ok(sharedFile);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}

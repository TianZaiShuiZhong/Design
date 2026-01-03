package com.example.blog.service;

import com.example.blog.entity.SharedFile;
import com.example.blog.repository.SharedFileRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Random;
import java.util.UUID;

@Service
public class SharedFileService {

    private final SharedFileRepository sharedFileRepository;

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    public SharedFileService(SharedFileRepository sharedFileRepository) {
        this.sharedFileRepository = sharedFileRepository;
    }

    public SharedFile uploadFile(MultipartFile file, int hours, int limit) throws IOException {
        // Ensure upload directory exists
        File directory = new File(uploadDir);
        if (!directory.exists()) {
            directory.mkdirs();
        }

        // Save file to disk
        String originalFilename = file.getOriginalFilename();
        String storedFilename = UUID.randomUUID().toString() + "_" + originalFilename;
        Path path = Paths.get(uploadDir, storedFilename);
        Files.copy(file.getInputStream(), path);

        // Generate code
        String code = generateCode();
        while (sharedFileRepository.findByCode(code).isPresent()) {
            code = generateCode();
        }

        // Create entity
        SharedFile sharedFile = new SharedFile();
        sharedFile.setFileName(originalFilename);
        sharedFile.setFilePath(path.toString());
        sharedFile.setCode(code);
        sharedFile.setExpiresAt(LocalDateTime.now().plusHours(hours));
        sharedFile.setDownloadLimit(limit);
        
        return sharedFileRepository.save(sharedFile);
    }

    public SharedFile getFileByCode(String code) {
        SharedFile file = sharedFileRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("File not found"));

        if (file.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("File expired");
        }

        if (file.getDownloadLimit() != -1 && file.getDownloadCount() >= file.getDownloadLimit()) {
            throw new RuntimeException("Download limit reached");
        }

        return file;
    }

    public void incrementDownloadCount(SharedFile file) {
        file.setDownloadCount(file.getDownloadCount() + 1);
        sharedFileRepository.save(file);
    }

    private String generateCode() {
        String chars = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        StringBuilder sb = new StringBuilder();
        Random random = new Random();
        for (int i = 0; i < 6; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }
}

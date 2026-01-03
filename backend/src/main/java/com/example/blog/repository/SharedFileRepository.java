package com.example.blog.repository;

import com.example.blog.entity.SharedFile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SharedFileRepository extends JpaRepository<SharedFile, Long> {
    Optional<SharedFile> findByCode(String code);
}

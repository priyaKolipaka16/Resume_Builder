package com.smarthire.repository;

import com.smarthire.entity.Resume;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ResumeRepository extends JpaRepository<Resume, Long> {
    Optional<Resume> findFirstByUserIdOrderByUploadedAtDescIdDesc(Long userId);
}

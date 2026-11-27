package com.smarthire.controller;

import com.smarthire.dto.ResumeResponse;
import com.smarthire.security.AuthUser;
import com.smarthire.service.ResumeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/resumes")
public class ResumeController {
    private final ResumeService resumes;

    public ResumeController(ResumeService resumes) {
        this.resumes = resumes;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResumeResponse> upload(@AuthenticationPrincipal AuthUser user,
                                                 @RequestPart("file") MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED).body(resumes.upload(user.id(), file));
    }

    @GetMapping("/latest")
    public ResumeResponse latest(@AuthenticationPrincipal AuthUser user) {
        return resumes.latest(user.id());
    }
}

package com.smarthire.dto;

import java.util.List;
import java.util.Map;

public record ResumeResponse(
        Long id,
        String originalFilename,
        long sizeBytes,
        String parseStatus,
        String message,
        String uploadedAt,
        List<String> skills,
        Map<String, List<String>> sections
) {}

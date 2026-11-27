package com.smarthire.dto;

import java.util.List;

public record RecommendationResponse(
        String source,
        boolean demo,
        String fetchedAt,
        String message,
        List<String> resumeSkills,
        List<JobMatch> items
) {}

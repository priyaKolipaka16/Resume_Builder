package com.smarthire.dto;

import java.util.List;

/** A job plus an estimated match against the candidate's resume skills. score is null when it cannot be estimated. */
public record JobMatch(
        String id,
        String title,
        String company,
        String location,
        Integer score,
        List<String> matchedSkills,
        List<String> missingSkills,
        String explanation,
        String applyUrl,
        String postedAt,
        String snippet
) {}

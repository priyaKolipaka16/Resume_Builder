package com.smarthire.util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Splits resume text into rough sections by recognising common headings.
 * Returns only education, experience and projects, each capped in size. Output is plain text.
 */
public final class SectionExtractor {

    private static final Map<String, String> KEYS = new LinkedHashMap<>();
    private static final Set<String> STOPPERS = Set.of(
            "skills", "technical skills", "certifications", "certificates", "achievements", "summary",
            "objective", "profile", "career objective", "languages", "interests", "awards", "publications",
            "references", "extracurricular", "extracurricular activities", "hobbies", "courses",
            "declaration", "personal details", "contact", "links", "coursework");

    static {
        for (String h : new String[]{"education", "academic background", "academics", "qualifications", "academic qualifications"})
            KEYS.put(h, "education");
        for (String h : new String[]{"experience", "work experience", "professional experience", "employment",
                "employment history", "internships", "internship", "internship experience"})
            KEYS.put(h, "experience");
        for (String h : new String[]{"projects", "academic projects", "personal projects", "project work", "key projects"})
            KEYS.put(h, "projects");
    }

    private static final int MAX_LINES = 12;
    private static final int MAX_LINE_LENGTH = 200;

    private SectionExtractor() {}

    public static Map<String, List<String>> extract(String text) {
        Map<String, List<String>> result = new LinkedHashMap<>();
        if (text == null || text.isBlank()) return result;

        String current = null;
        for (String raw : text.split("\\R")) {
            String line = raw.strip();
            if (line.isEmpty()) continue;

            String heading = normaliseHeading(line);
            if (heading != null) {
                if (KEYS.containsKey(heading)) {
                    current = KEYS.get(heading);
                    result.computeIfAbsent(current, k -> new ArrayList<>());
                } else if (STOPPERS.contains(heading)) {
                    current = null;
                }
                continue;
            }
            if (current != null) {
                List<String> lines = result.get(current);
                if (lines.size() < MAX_LINES) {
                    lines.add(line.length() > MAX_LINE_LENGTH ? line.substring(0, MAX_LINE_LENGTH) : line);
                }
            }
        }
        result.values().removeIf(List::isEmpty);
        return result;
    }

    /** Returns a lowercase heading if the line looks like a heading, otherwise null. */
    private static String normaliseHeading(String line) {
        if (line.length() > 40) return null;
        String h = line.toLowerCase().replaceAll("[:\\-\u2013\u2014_*#|]+$", "").replaceAll("^[#*\\-\u2022\\s]+", "").strip();
        if (KEYS.containsKey(h) || STOPPERS.contains(h)) return h;
        return null;
    }
}

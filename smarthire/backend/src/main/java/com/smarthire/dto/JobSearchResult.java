package com.smarthire.dto;

import java.util.List;

public record JobSearchResult(List<Job> jobs, String source, boolean demo, String message) {}

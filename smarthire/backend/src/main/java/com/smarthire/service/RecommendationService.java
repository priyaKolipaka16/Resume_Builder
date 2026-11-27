package com.smarthire.service;

import com.smarthire.dto.Job;
import com.smarthire.dto.JobMatch;
import com.smarthire.dto.JobSearchResult;
import com.smarthire.dto.RecommendationResponse;
import com.smarthire.entity.Resume;
import com.smarthire.exception.ApiException;
import com.smarthire.repository.ResumeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class RecommendationService {
    private static final Logger log = LoggerFactory.getLogger(RecommendationService.class);

    private final ResumeRepository resumes;
    private final ResumeService resumeService;
    private final AdzunaClient adzuna;
    private final MatchingService matching;
    private final boolean allowSampleFallback;

    public RecommendationService(ResumeRepository resumes, ResumeService resumeService, AdzunaClient adzuna,
                                 MatchingService matching,
                                 @Value("${app.jobs.allow-sample-fallback:true}") boolean allowSampleFallback) {
        this.resumes = resumes;
        this.resumeService = resumeService;
        this.adzuna = adzuna;
        this.matching = matching;
        this.allowSampleFallback = allowSampleFallback;
    }

    public RecommendationResponse recommend(Long userId) {
        Resume resume = resumes.findFirstByUserIdOrderByUploadedAtDescIdDesc(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.CONFLICT, "Upload a resume before requesting recommendations."));
        List<String> skills = resumeService.readSkills(resume);
        if (!"PARSED".equals(resume.getParseStatus()) || skills.isEmpty()) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "We could not read any skills from your latest resume. Upload a text-based PDF or DOCX that includes a Skills section.");
        }

        JobSearchResult result = findJobs(skills);
        List<JobMatch> items = matching.rank(new LinkedHashSet<>(skills), result.jobs());
        return new RecommendationResponse(result.source(), result.demo(), Instant.now().toString(),
                result.message(), skills, items);
    }

    private JobSearchResult findJobs(List<String> skills) {
        if (adzuna.isConfigured()) {
            try {
                List<Job> jobs = adzuna.search(skills);
                return new JobSearchResult(jobs, "Adzuna", false,
                        jobs.isEmpty() ? "No live listings matched your skills right now." : null);
            } catch (RuntimeException ex) {
                log.warn("Live job search failed: {}", ex.getClass().getSimpleName());
                return fallback("The live job source could not be reached.");
            }
        }
        return fallback("Live jobs are not configured on this server.");
    }

    private JobSearchResult fallback(String reason) {
        if (!allowSampleFallback) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, reason + " Please try again later.");
        }
        return new JobSearchResult(SampleJobs.all(), "Sample data", true,
                reason + " Showing sample listings for demonstration only. These are not real openings.");
    }
}

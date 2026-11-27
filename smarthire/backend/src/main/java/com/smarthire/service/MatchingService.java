package com.smarthire.service;

import com.smarthire.dto.Job;
import com.smarthire.dto.JobMatch;
import com.smarthire.util.SkillExtractor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Estimates how well a candidate's skills fit each job.
 * Required skills are the catalog skills found in the job title and description.
 * Skills that appear in the title count double. Score = weighted share of required skills the candidate has.
 * This is an estimate only: job descriptions from some sources are short snippets.
 */
@Service
public class MatchingService {

    private static final int MAX_MISSING_SHOWN = 5;
    private static final int SNIPPET_LENGTH = 400;

    public List<JobMatch> rank(Set<String> candidateSkills, List<Job> jobs) {
        List<JobMatch> matches = new ArrayList<>();
        for (Job job : jobs) {
            matches.add(match(candidateSkills, job));
        }
        matches.sort(Comparator
                .comparing((JobMatch m) -> m.score() == null ? -1 : m.score()).reversed()
                .thenComparing(m -> m.title() == null ? "" : m.title()));
        return matches;
    }

    public JobMatch match(Set<String> candidateSkills, Job job) {
        String title = job.title() == null ? "" : job.title();
        String description = job.description() == null ? "" : job.description();

        Set<String> titleSkills = SkillExtractor.extract(title);
        Set<String> required = new LinkedHashSet<>(titleSkills);
        required.addAll(SkillExtractor.extract(description));

        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        int totalWeight = 0;
        int matchedWeight = 0;
        for (String skill : required) {
            int weight = titleSkills.contains(skill) ? 2 : 1;
            totalWeight += weight;
            if (candidateSkills.contains(skill)) {
                matched.add(skill);
                matchedWeight += weight;
            } else {
                missing.add(skill);
            }
        }

        Integer score;
        String explanation;
        if (required.isEmpty()) {
            score = null;
            explanation = "This listing does not mention skills we can recognise, so a match could not be estimated.";
        } else {
            score = (int) Math.round(100.0 * matchedWeight / totalWeight);
            List<String> shownMissing = missing.size() > MAX_MISSING_SHOWN ? missing.subList(0, MAX_MISSING_SHOWN) : missing;
            explanation = "You have " + matched.size() + " of " + required.size()
                    + " skills mentioned in this listing (skills in the job title count double)."
                    + (shownMissing.isEmpty() ? "" : " Not found on your resume: " + String.join(", ", shownMissing) + ".");
        }

        String snippet = description.length() > SNIPPET_LENGTH ? description.substring(0, SNIPPET_LENGTH) + "..." : description;
        return new JobMatch(job.id(), title, job.company(), job.location(), score, matched, missing,
                explanation, job.applyUrl(), job.postedAt(), snippet);
    }
}

package com.smarthire.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.smarthire.dto.Job;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Live job listings from the Adzuna developer API (https://developer.adzuna.com). Requires an app id and key. */
@Component
public class AdzunaClient {
    private final String appId;
    private final String appKey;
    private final String country;
    private final int limit;
    private final RestClient rest;

    public AdzunaClient(@Value("${app.jobs.adzuna-app-id:}") String appId,
                        @Value("${app.jobs.adzuna-app-key:}") String appKey,
                        @Value("${app.jobs.adzuna-country:in}") String country,
                        @Value("${app.jobs.results-limit:20}") int limit) {
        this.appId = appId;
        this.appKey = appKey;
        this.country = country;
        this.limit = limit;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(10000);
        this.rest = RestClient.builder().requestFactory(factory).build();
    }

    public boolean isConfigured() {
        return !appId.isBlank() && !appKey.isBlank();
    }

    /** Throws a RuntimeException on network or API failure; callers decide how to degrade. The URL (with key) is never logged. */
    public List<Job> search(Collection<String> skills) {
        String what = skills.stream().limit(5).map(String::toLowerCase).collect(Collectors.joining(" "));
        URI uri = UriComponentsBuilder
                .fromUriString("https://api.adzuna.com/v1/api/jobs/" + country + "/search/1")
                .queryParam("app_id", "{appId}")
                .queryParam("app_key", "{appKey}")
                .queryParam("results_per_page", limit)
                .queryParam("what_or", "{what}")
                .queryParam("content-type", "application/json")
                .encode()
                .buildAndExpand(Map.of("appId", appId, "appKey", appKey, "what", what))
                .toUri();

        JsonNode root = rest.get().uri(uri).retrieve().body(JsonNode.class);
        List<Job> jobs = new ArrayList<>();
        if (root == null) return jobs;
        for (JsonNode n : root.path("results")) {
            String id = n.path("id").asText("");
            String title = clean(n.path("title").asText(""));
            if (id.isBlank() || title.isBlank()) continue;
            String url = n.path("redirect_url").asText("");
            jobs.add(new Job(
                    id,
                    title,
                    clean(n.path("company").path("display_name").asText("")),
                    clean(n.path("location").path("display_name").asText("")),
                    clean(n.path("description").asText("")),
                    url.startsWith("https://") ? url : null,
                    n.path("created").asText("")));
        }
        return jobs;
    }

    private static String clean(String s) {
        return s.replaceAll("<[^>]*>", "").replace("&amp;", "&").replace("&nbsp;", " ").strip();
    }
}

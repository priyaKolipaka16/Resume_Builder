package com.smarthire.controller;

import com.smarthire.dto.RecommendationResponse;
import com.smarthire.security.AuthUser;
import com.smarthire.service.RecommendationService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {
    private final RecommendationService recommendations;

    public RecommendationController(RecommendationService recommendations) {
        this.recommendations = recommendations;
    }

    @GetMapping
    public RecommendationResponse get(@AuthenticationPrincipal AuthUser user) {
        return recommendations.recommend(user.id());
    }
}

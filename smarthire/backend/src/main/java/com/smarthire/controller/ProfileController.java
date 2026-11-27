package com.smarthire.controller;

import com.smarthire.dto.ProfileDto;
import com.smarthire.security.AuthUser;
import com.smarthire.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {
    private final ProfileService profiles;

    public ProfileController(ProfileService profiles) {
        this.profiles = profiles;
    }

    @GetMapping
    public ProfileDto get(@AuthenticationPrincipal AuthUser user) {
        return profiles.get(user.id());
    }

    @PutMapping
    public ProfileDto save(@AuthenticationPrincipal AuthUser user, @Valid @RequestBody ProfileDto dto) {
        return profiles.save(user.id(), dto);
    }
}

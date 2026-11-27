package com.smarthire.service;

import com.smarthire.dto.ProfileDto;
import com.smarthire.entity.CandidateProfile;
import com.smarthire.repository.CandidateProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService {
    private final CandidateProfileRepository profiles;

    public ProfileService(CandidateProfileRepository profiles) {
        this.profiles = profiles;
    }

    private static String clean(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    private static ProfileDto toDto(CandidateProfile p) {
        return new ProfileDto(p.getHeadline(), p.getEducation(), p.getExperienceSummary(), p.getLocation());
    }

    @Transactional(readOnly = true)
    public ProfileDto get(Long userId) {
        return profiles.findById(userId).map(ProfileService::toDto).orElse(new ProfileDto(null, null, null, null));
    }

    @Transactional
    public ProfileDto save(Long userId, ProfileDto dto) {
        CandidateProfile p = profiles.findById(userId).orElseGet(() -> new CandidateProfile(userId));
        p.setHeadline(clean(dto.headline()));
        p.setEducation(clean(dto.education()));
        p.setExperienceSummary(clean(dto.experienceSummary()));
        p.setLocation(clean(dto.location()));
        return toDto(profiles.save(p));
    }
}

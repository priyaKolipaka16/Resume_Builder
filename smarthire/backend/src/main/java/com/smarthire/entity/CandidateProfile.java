package com.smarthire.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "candidate_profiles")
public class CandidateProfile {
    @Id
    private Long userId;

    @Column(length = 150)
    private String headline;

    @Column(length = 2000)
    private String education;

    @Column(length = 4000)
    private String experienceSummary;

    @Column(length = 100)
    private String location;

    public CandidateProfile() {}
    public CandidateProfile(Long userId) { this.userId = userId; }

    public Long getUserId() { return userId; }
    public String getHeadline() { return headline; }
    public void setHeadline(String headline) { this.headline = headline; }
    public String getEducation() { return education; }
    public void setEducation(String education) { this.education = education; }
    public String getExperienceSummary() { return experienceSummary; }
    public void setExperienceSummary(String experienceSummary) { this.experienceSummary = experienceSummary; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
}

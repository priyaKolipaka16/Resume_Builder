package com.smarthire.dto;

import jakarta.validation.constraints.Size;

public record ProfileDto(
        @Size(max = 150, message = "Headline must be 150 characters or fewer.") String headline,
        @Size(max = 2000, message = "Education must be 2000 characters or fewer.") String education,
        @Size(max = 4000, message = "Experience summary must be 4000 characters or fewer.") String experienceSummary,
        @Size(max = 100, message = "Location must be 100 characters or fewer.") String location
) {}

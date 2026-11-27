package com.smarthire.dto;

/** A job listing as returned by a job source, before matching. */
public record Job(String id, String title, String company, String location, String description, String applyUrl, String postedAt) {}

package com.smarthire.dto;

public record UserDto(Long id, String fullName, String email, String phone, boolean emailVerified, boolean phoneVerified) {}

package com.smarthire.security;

/** The authenticated caller, derived only from a validated JWT. */
public record AuthUser(Long id, String email) {}

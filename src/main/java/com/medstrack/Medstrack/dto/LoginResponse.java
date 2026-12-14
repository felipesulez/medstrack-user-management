package com.medstrack.Medstrack.dto;

public record LoginResponse(String accessToken, String tokenType, long expiresIn) {}

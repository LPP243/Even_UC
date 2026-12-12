package ca.collegeuniversel.evenuc_api.dto;

public record AuthResponse(
        String token,
        String type,
        String nom,
        String role
) {}
package com.nexusgate.userservice.dto;
import jakarta.validation.constraints.*;
public record UserProfileRequest(@NotBlank @Email @Size(max=254) String email,@NotBlank @Size(max=120) String displayName) {}

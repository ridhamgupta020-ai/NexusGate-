package com.nexusgate.userservice.dto;
import com.nexusgate.userservice.model.UserProfile; import java.time.Instant;
public record UserProfileResponse(Long id,String email,String displayName,Instant createdAt,Instant updatedAt){public static UserProfileResponse from(UserProfile u){return new UserProfileResponse(u.getId(),u.getEmail(),u.getDisplayName(),u.getCreatedAt(),u.getUpdatedAt());}}

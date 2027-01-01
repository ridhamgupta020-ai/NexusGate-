package com.nexusgate.userservice.model;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="user_profiles") public class UserProfile {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true,length=254) private String email;
 @Column(name="display_name",nullable=false,length=120) private String displayName;
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
 @Column(name="updated_at",nullable=false) private Instant updatedAt;
 protected UserProfile(){} public UserProfile(String email,String displayName){this.email=email;this.displayName=displayName;}
 @PrePersist void insert(){Instant n=Instant.now();createdAt=n;updatedAt=n;} @PreUpdate void updateTimestamp(){updatedAt=Instant.now();}
 public Long getId(){return id;}public String getEmail(){return email;}public String getDisplayName(){return displayName;}public Instant getCreatedAt(){return createdAt;}public Instant getUpdatedAt(){return updatedAt;}
 public void update(String e,String d){email=e;displayName=d;}
}

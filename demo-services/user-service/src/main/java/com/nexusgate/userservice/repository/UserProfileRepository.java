package com.nexusgate.userservice.repository;
import com.nexusgate.userservice.model.UserProfile; import org.springframework.data.jpa.repository.JpaRepository;
public interface UserProfileRepository extends JpaRepository<UserProfile,Long>{boolean existsByEmailIgnoreCase(String email);}

package com.nexusgate.userservice.service;
import com.nexusgate.userservice.dto.UserProfileRequest; import com.nexusgate.userservice.model.UserProfile; import com.nexusgate.userservice.repository.UserProfileRepository;
import jakarta.persistence.EntityNotFoundException; import org.springframework.data.domain.*; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
@Service public class UserProfileService{private final UserProfileRepository repo;public UserProfileService(UserProfileRepository repo){this.repo=repo;}
 @Transactional(readOnly=true) public Page<UserProfile> list(Pageable pageable){return repo.findAll(pageable);} @Transactional(readOnly=true) public UserProfile get(long id){return repo.findById(id).orElseThrow(()->new EntityNotFoundException("User profile not found"));}
 @Transactional public UserProfile create(UserProfileRequest r){if(repo.existsByEmailIgnoreCase(r.email()))throw new IllegalArgumentException("Email is already registered");return repo.save(new UserProfile(r.email().trim().toLowerCase(),r.displayName().trim()));}
 @Transactional public UserProfile update(long id,UserProfileRequest r){UserProfile u=get(id);if(!u.getEmail().equalsIgnoreCase(r.email())&&repo.existsByEmailIgnoreCase(r.email()))throw new IllegalArgumentException("Email is already registered");u.update(r.email().trim().toLowerCase(),r.displayName().trim());return u;}
 @Transactional public void delete(long id){if(!repo.existsById(id))throw new EntityNotFoundException("User profile not found");repo.deleteById(id);}}

package com.nexusgate.userservice.controller;
import com.nexusgate.userservice.dto.*;import com.nexusgate.userservice.service.UserProfileService;import jakarta.validation.Valid;
import org.springframework.data.domain.*;import org.springframework.http.*;import org.springframework.web.bind.annotation.*;import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
@RestController @RequestMapping("/users") public class UserProfileController{private final UserProfileService service;public UserProfileController(UserProfileService s){service=s;}
 @GetMapping public Page<UserProfileResponse> list(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size){if(page<0||size<1||size>100)throw new IllegalArgumentException("Invalid pagination");return service.list(PageRequest.of(page,size,Sort.by("id"))).map(UserProfileResponse::from);}
 @GetMapping("/{id}") public UserProfileResponse get(@PathVariable long id){return UserProfileResponse.from(service.get(id));}
 @PostMapping public ResponseEntity<UserProfileResponse> create(@Valid @RequestBody UserProfileRequest r){var u=service.create(r);return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(u.getId()).toUri()).body(UserProfileResponse.from(u));}
 @PutMapping("/{id}") public UserProfileResponse update(@PathVariable long id,@Valid @RequestBody UserProfileRequest r){return UserProfileResponse.from(service.update(id,r));}
 @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable long id){service.delete(id);return ResponseEntity.noContent().build();}}

package com.nexusgate.userservice.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.nexusgate.userservice.dto.UserProfileRequest;
import com.nexusgate.userservice.model.UserProfile;
import com.nexusgate.userservice.repository.UserProfileRepository;
import org.junit.jupiter.api.Test;

class UserProfileServiceTest {
    private final UserProfileRepository repository = mock(UserProfileRepository.class);
    private final UserProfileService service = new UserProfileService(repository);

    @Test void normalizesNewProfileEmail() {
        when(repository.existsByEmailIgnoreCase("person@example.test")).thenReturn(false);
        when(repository.save(any(UserProfile.class))).thenAnswer(invocation -> invocation.getArgument(0));
        UserProfile result = service.create(new UserProfileRequest("Person@Example.Test", "Person"));
        assertEquals("person@example.test", result.getEmail());
    }

    @Test void rejectsDuplicateEmail() {
        when(repository.existsByEmailIgnoreCase("person@example.test")).thenReturn(true);
        assertThrows(IllegalArgumentException.class,
                () -> service.create(new UserProfileRequest("person@example.test", "Person")));
        verify(repository, never()).save(any());
    }
}

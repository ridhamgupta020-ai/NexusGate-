package com.nexusgate.controlplane;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import com.nexusgate.controlplane.apikey.*;
import com.nexusgate.controlplane.user.*;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ApiKeyManagementServiceTest {
    private final ApiKeyRepository keys=mock(ApiKeyRepository.class);
    private final UserRepository users=mock(UserRepository.class);
    private final ApiKeyManagementService service=new ApiKeyManagementService(keys,users);

    @Test void rawCredentialIsReturnedOnceAndOnlyHashIsPersisted(){
        when(users.findById(5L)).thenReturn(Optional.of(new UserEntity("subject-5","dev@example.test","Dev")));
        when(keys.save(any(ApiKeyEntity.class))).thenAnswer(call->call.getArgument(0));
        ApiKeyResponse created=service.create(5L,new ApiKeyRequest("local integration",null));
        assertNotNull(created.rawKey());assertTrue(created.rawKey().startsWith("ng_"));
        var captor=org.mockito.ArgumentCaptor.forClass(ApiKeyEntity.class);verify(keys).save(captor.capture());
        assertNotEquals(created.rawKey(),captor.getValue().getKeyHash());
        assertEquals(64,captor.getValue().getKeyHash().length());
    }
}

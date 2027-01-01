package com.nexusgate.controlplane;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.nexusgate.controlplane.ratelimit.RateLimitPolicyRepository;
import com.nexusgate.controlplane.route.*;
import com.nexusgate.controlplane.upstream.*;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class RouteManagementServiceTest {
    private final RouteRepository routes=mock(RouteRepository.class);
    private final UpstreamServiceRepository upstreams=mock(UpstreamServiceRepository.class);
    private final RateLimitPolicyRepository limits=mock(RateLimitPolicyRepository.class);
    private final RoutePublicationService publication=mock(RoutePublicationService.class);

    @Test void rejectsUnapprovedUpstreamHost(){
        UpstreamServiceEntity upstream=new UpstreamServiceEntity("catalog");upstream.addInstance(new UpstreamInstanceEntity("http://metadata.internal/latest",1));
        when(upstreams.findById(1L)).thenReturn(Optional.of(upstream));
        RouteManagementService service=new RouteManagementService(routes,upstreams,limits,publication,"catalog.local,product-service");
        RouteRequest request=new RouteRequest("catalog","/api/catalog/**",1L,List.of("GET"),"PUBLIC",null,0,true);
        assertThrows(IllegalArgumentException.class,()->service.create(request));
        verify(routes,never()).save(any());
    }

    @Test void rejectsPersonalizedResponseCaching(){
        UpstreamServiceEntity upstream=new UpstreamServiceEntity("catalog");upstream.addInstance(new UpstreamInstanceEntity("http://catalog.local:8080",1));
        when(upstreams.findById(1L)).thenReturn(Optional.of(upstream));
        RouteManagementService service=new RouteManagementService(routes,upstreams,limits,publication,"catalog.local");
        RouteRequest request=new RouteRequest("catalog","/api/catalog/**",1L,List.of("GET"),"JWT",null,60,true);
        assertThrows(IllegalArgumentException.class,()->service.create(request));
    }
}

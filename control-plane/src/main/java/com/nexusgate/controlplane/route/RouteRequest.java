package com.nexusgate.controlplane.route;
import jakarta.validation.constraints.*;import java.util.List;
public record RouteRequest(@NotBlank @Pattern(regexp="[a-zA-Z0-9_-]{2,100}") String routeKey,@NotBlank @Size(max=300) String pathPattern,@NotNull Long upstreamServiceId,@NotEmpty List<@Pattern(regexp="GET|POST|PUT|PATCH|DELETE|OPTIONS") String> methods,@NotBlank @Pattern(regexp="PUBLIC|API_KEY|JWT|ADMIN") String authorizationPolicy,Long rateLimitPolicyId,@Min(0) @Max(86400) int cacheTtlSeconds,boolean enabled){}

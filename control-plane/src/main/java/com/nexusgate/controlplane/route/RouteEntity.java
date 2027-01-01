package com.nexusgate.controlplane.route;
import com.nexusgate.controlplane.upstream.UpstreamServiceEntity;import com.nexusgate.controlplane.ratelimit.RateLimitPolicyEntity;import jakarta.persistence.*;import java.time.Instant;
@Entity @Table(name="routes") public class RouteEntity{
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;@Column(name="route_key",nullable=false,unique=true,length=100) private String routeKey;
 @Column(name="path_pattern",nullable=false,unique=true,length=300) private String pathPattern;@ManyToOne(fetch=FetchType.LAZY,optional=false)@JoinColumn(name="upstream_service_id") private UpstreamServiceEntity upstream;
 @Column(nullable=false,length=100)private String methods="GET,POST,PUT,PATCH,DELETE";@Column(name="authorization_policy",nullable=false,length=32)private String authorizationPolicy="PUBLIC";
 @ManyToOne(fetch=FetchType.LAZY)@JoinColumn(name="rate_limit_policy_id")private RateLimitPolicyEntity rateLimitPolicy;@Column(name="cache_ttl_seconds",nullable=false)private int cacheTtlSeconds;@Column(nullable=false)private boolean enabled=true;@Column(nullable=false)private long version=1;
 @Column(name="created_at",nullable=false,updatable=false)private Instant createdAt;@Column(name="updated_at",nullable=false)private Instant updatedAt;
 protected RouteEntity(){}public RouteEntity(String k,String p,UpstreamServiceEntity u,String m,String a,RateLimitPolicyEntity l,int ttl){routeKey=k;pathPattern=p;upstream=u;methods=m;authorizationPolicy=a;rateLimitPolicy=l;cacheTtlSeconds=ttl;}
 @PrePersist void insert(){Instant n=Instant.now();createdAt=n;updatedAt=n;}@PreUpdate void update(){updatedAt=Instant.now();version++;}
 public Long getId(){return id;}public String getRouteKey(){return routeKey;}public String getPathPattern(){return pathPattern;}public UpstreamServiceEntity getUpstream(){return upstream;}public String getMethods(){return methods;}public String getAuthorizationPolicy(){return authorizationPolicy;}public RateLimitPolicyEntity getRateLimitPolicy(){return rateLimitPolicy;}public int getCacheTtlSeconds(){return cacheTtlSeconds;}public boolean isEnabled(){return enabled;}public long getVersion(){return version;}public Instant getCreatedAt(){return createdAt;}public Instant getUpdatedAt(){return updatedAt;}
 public void change(String p,UpstreamServiceEntity u,String m,String a,RateLimitPolicyEntity l,int ttl,boolean e){pathPattern=p;upstream=u;methods=m;authorizationPolicy=a;rateLimitPolicy=l;cacheTtlSeconds=ttl;enabled=e;}
 public void setEnabled(boolean e){enabled=e;}}

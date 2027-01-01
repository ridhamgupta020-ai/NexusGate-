package com.nexusgate.controlplane.route;
import java.util.*;import org.springframework.data.jpa.repository.JpaRepository;
public interface RouteRepository extends JpaRepository<RouteEntity,Long>{Optional<RouteEntity> findByRouteKey(String routeKey);List<RouteEntity> findAllByEnabledTrueOrderByIdAsc();}

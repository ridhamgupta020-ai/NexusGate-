package com.nexusgate.controlplane.upstream;import java.util.*;import org.springframework.data.jpa.repository.JpaRepository;
public interface UpstreamServiceRepository extends JpaRepository<UpstreamServiceEntity,Long>{Optional<UpstreamServiceEntity> findByName(String name);}

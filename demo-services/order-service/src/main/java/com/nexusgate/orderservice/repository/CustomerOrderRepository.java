package com.nexusgate.orderservice.repository;
import com.nexusgate.orderservice.model.CustomerOrder;import org.springframework.data.jpa.repository.JpaRepository;import org.springframework.data.domain.*;
public interface CustomerOrderRepository extends JpaRepository<CustomerOrder,Long>{Page<CustomerOrder> findByCustomerId(Long customerId,Pageable pageable);}

package com.nexusgate.orderservice.dto;
import com.nexusgate.orderservice.model.CustomerOrder;import java.math.BigDecimal;import java.time.Instant;
public record OrderResponse(Long id,Long customerId,String status,BigDecimal total,String note,Instant createdAt,Instant updatedAt){public static OrderResponse from(CustomerOrder o){return new OrderResponse(o.getId(),o.getCustomerId(),o.getStatus().name(),o.getTotal(),o.getNote(),o.getCreatedAt(),o.getUpdatedAt());}}

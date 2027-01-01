package com.nexusgate.orderservice.dto;
import com.nexusgate.orderservice.model.CustomerOrder;import jakarta.validation.constraints.NotNull;
public record UpdateOrderStatusRequest(@NotNull CustomerOrder.Status status){}

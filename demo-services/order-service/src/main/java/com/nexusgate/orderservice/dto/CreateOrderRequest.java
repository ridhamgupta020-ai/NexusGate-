package com.nexusgate.orderservice.dto;
import jakarta.validation.constraints.*;import java.math.BigDecimal;
public record CreateOrderRequest(@NotNull @Positive Long customerId,@NotNull @DecimalMin("0.01") @Digits(integer=10,fraction=2) BigDecimal total,@Size(max=1000) String note){}

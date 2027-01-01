package com.nexusgate.product.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record ProductRequest(@NotBlank @Size(max=160) String name, @NotBlank @Size(max=2000) String description,
 @NotBlank @Size(max=80) String category, @NotNull @DecimalMin("0.00") @Digits(integer=10,fraction=2) BigDecimal price) {}

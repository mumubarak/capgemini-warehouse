package com.capgemini.warehouse.dto.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record SellRequestDTO(
    @JsonProperty("product_id") @NotNull(message = "Product ID is required") Long productId,
    @Min(value = 1, message = "Quantity must be at least 1") int quantity) {}

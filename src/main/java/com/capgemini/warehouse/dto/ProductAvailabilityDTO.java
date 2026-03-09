package com.capgemini.warehouse.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ProductAvailabilityDTO(
    String name, @JsonProperty("available_quantity") int availableQuantity) {}

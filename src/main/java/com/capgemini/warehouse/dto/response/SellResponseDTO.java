package com.capgemini.warehouse.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record SellResponseDTO(String status, @JsonProperty("message") String message) {}

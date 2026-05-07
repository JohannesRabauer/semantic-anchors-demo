package dev.rabauer.rest.dto;

import jakarta.validation.constraints.NotBlank;

public record StationCreateRequest(@NotBlank String name) {}

package com.emobile.springtodo.dto.response;

import lombok.Builder;

import java.util.UUID;

@Builder
public record DeleteResponseDto(
        String message,
        UUID id
) {
}

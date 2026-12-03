package com.rotana.springmvc.dto.media;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record MediaResponse(Long id,
                            String fileName,
                            String contentType,
                            long size,
                            String url,
                            LocalDateTime createdAt,
                            LocalDateTime updatedAt
) {
}
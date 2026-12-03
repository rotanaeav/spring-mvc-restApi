package com.rotana.springmvc.dto.media;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record CreateMediaRequest(
        @NotBlank String fileName,
        String contentType,
        @NotNull @PositiveOrZero Long size,
        @NotBlank String url
) {
}

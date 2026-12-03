package com.rotana.springmvc.dto.media;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record UpdateMediaRequest(
        @NotBlank String fileName
) {
}

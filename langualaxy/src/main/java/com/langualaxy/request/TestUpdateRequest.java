package com.langualaxy.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TestUpdateRequest(@NotBlank String title, @NotNull Long version) {
}

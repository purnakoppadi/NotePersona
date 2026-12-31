package com.notepersona.dto;

import jakarta.validation.constraints.NotBlank;

/** Request to move a saved note to another category. */
public record ChangeCategoryRequest(
    @NotBlank(message = "category is required.")
    String category
) {
}

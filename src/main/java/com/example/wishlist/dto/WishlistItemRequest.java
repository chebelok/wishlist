package com.example.wishlist.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record WishlistItemRequest(
        @NotBlank(message = "Item name is required")
        @Size(max = 255, message = "Item name must be at most 255 characters")
        String name,

        @Size(max = 2048, message = "URL must be at most 2048 characters")
        String url,

        @Size(max = 1000, message = "Description must be at most 1000 characters")
        String description
) {
}

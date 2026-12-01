package com.example.wishlist.dto;

public record WishlistItemDTO(
        Long id,
        Long wishlistId,
        String name,
        String url,
        String description,
        Boolean reserved,
        boolean reservedByMe
) {
}

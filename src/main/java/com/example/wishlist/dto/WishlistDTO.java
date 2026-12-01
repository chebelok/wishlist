package com.example.wishlist.dto;

import java.util.List;

public record WishlistDTO(
        Long id,
        Long ownerId,
        String ownerUsername,
        String title,
        String description,
        boolean ownedByMe,
        List<WishlistItemDTO> items
) {
}

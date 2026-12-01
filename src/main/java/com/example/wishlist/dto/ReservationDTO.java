package com.example.wishlist.dto;

import java.time.Instant;

public record ReservationDTO(
        Long id,
        Long itemId,
        String itemName,
        String itemUrl,
        Long wishlistId,
        String wishlistTitle,
        String ownerUsername,
        String reservedByUsername,
        Instant reservedAt
) {
}

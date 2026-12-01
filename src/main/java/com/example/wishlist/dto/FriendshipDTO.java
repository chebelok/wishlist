package com.example.wishlist.dto;

import com.example.wishlist.entity.FriendshipStatus;

import java.time.Instant;

public record FriendshipDTO(
        Long id,
        Long requesterId,
        String requesterUsername,
        Long addresseeId,
        String addresseeUsername,
        FriendshipStatus status,
        Instant createdAt
) {
}

package com.example.wishlist.dto;

import jakarta.validation.constraints.NotBlank;

public record FriendRequest(
        @NotBlank(message = "Username or email is required")
        String usernameOrEmail
) {
}

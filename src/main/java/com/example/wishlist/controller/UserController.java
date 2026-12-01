package com.example.wishlist.controller;

import com.example.wishlist.dto.RegisterRequest;
import com.example.wishlist.dto.UserDTO;
import com.example.wishlist.dto.WishlistDTO;
import com.example.wishlist.service.UserService;
import com.example.wishlist.service.WishlistService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final WishlistService wishlistService;

    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserDTO register(@Valid @RequestBody RegisterRequest request) {
        return userService.register(request);
    }

    @GetMapping("/users/me")
    public UserDTO getCurrentUser(Authentication authentication) {
        return userService.getCurrentUserDto(authentication.getName());
    }

    @GetMapping("/users/{username}/wishlists")
    public List<WishlistDTO> getFriendWishlists(@PathVariable String username, Authentication authentication) {
        return wishlistService.getFriendWishlists(authentication.getName(), username);
    }
}

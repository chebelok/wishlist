package com.example.wishlist.controller;

import com.example.wishlist.dto.WishlistDTO;
import com.example.wishlist.dto.WishlistItemDTO;
import com.example.wishlist.dto.WishlistItemRequest;
import com.example.wishlist.dto.WishlistRequest;
import com.example.wishlist.service.WishlistService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/wishlists")
@RequiredArgsConstructor
public class WishlistApiController {

    private final WishlistService wishlistService;

    @GetMapping
    public List<WishlistDTO> getMyWishlists(Authentication authentication) {
        return wishlistService.getMyWishlists(authentication.getName());
    }

    @GetMapping("/{wishlistId}")
    public WishlistDTO getWishlist(@PathVariable Long wishlistId, Authentication authentication) {
        return wishlistService.getWishlist(authentication.getName(), wishlistId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WishlistDTO createWishlist(@Valid @RequestBody WishlistRequest request, Authentication authentication) {
        return wishlistService.createWishlist(authentication.getName(), request);
    }

    @PutMapping("/{wishlistId}")
    public WishlistDTO updateWishlist(
            @PathVariable Long wishlistId,
            @Valid @RequestBody WishlistRequest request,
            Authentication authentication
    ) {
        return wishlistService.updateWishlist(authentication.getName(), wishlistId, request);
    }

    @DeleteMapping("/{wishlistId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteWishlist(@PathVariable Long wishlistId, Authentication authentication) {
        wishlistService.deleteWishlist(authentication.getName(), wishlistId);
    }

    @PostMapping("/{wishlistId}/items")
    @ResponseStatus(HttpStatus.CREATED)
    public WishlistItemDTO addItem(
            @PathVariable Long wishlistId,
            @Valid @RequestBody WishlistItemRequest request,
            Authentication authentication
    ) {
        return wishlistService.addItem(authentication.getName(), wishlistId, request);
    }

    @PutMapping("/{wishlistId}/items/{itemId}")
    public WishlistItemDTO updateItem(
            @PathVariable Long wishlistId,
            @PathVariable Long itemId,
            @Valid @RequestBody WishlistItemRequest request,
            Authentication authentication
    ) {
        return wishlistService.updateItem(authentication.getName(), wishlistId, itemId, request);
    }

    @DeleteMapping("/{wishlistId}/items/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteItem(
            @PathVariable Long wishlistId,
            @PathVariable Long itemId,
            Authentication authentication
    ) {
        wishlistService.deleteItem(authentication.getName(), wishlistId, itemId);
    }
}

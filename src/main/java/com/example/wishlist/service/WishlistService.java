package com.example.wishlist.service;

import com.example.wishlist.dto.WishlistDTO;
import com.example.wishlist.dto.WishlistItemDTO;
import com.example.wishlist.dto.WishlistItemRequest;
import com.example.wishlist.dto.WishlistRequest;

import java.util.List;

public interface WishlistService {
    List<WishlistDTO> getMyWishlists(String username);

    List<WishlistDTO> getFriendWishlists(String viewerUsername, String friendUsername);

    WishlistDTO getWishlist(String viewerUsername, Long wishlistId);

    WishlistDTO createWishlist(String username, WishlistRequest request);

    WishlistDTO updateWishlist(String username, Long wishlistId, WishlistRequest request);

    void deleteWishlist(String username, Long wishlistId);

    WishlistItemDTO addItem(String username, Long wishlistId, WishlistItemRequest request);

    WishlistItemDTO updateItem(String username, Long wishlistId, Long itemId, WishlistItemRequest request);

    void deleteItem(String username, Long wishlistId, Long itemId);
}

package com.example.wishlist.repository;

import com.example.wishlist.entity.WishlistItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface WishlistItemRepository extends JpaRepository<WishlistItem, Long> {

    @Query("SELECT i FROM WishlistItem i JOIN FETCH i.wishlist w JOIN FETCH w.owner WHERE i.id = :id")
    Optional<WishlistItem> findByIdWithWishlistAndOwner(@Param("id") Long id);
}

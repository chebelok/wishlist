package com.example.wishlist.repository;

import com.example.wishlist.entity.Wishlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface WishlistRepository extends JpaRepository<Wishlist, Long> {

    @Query("SELECT DISTINCT w FROM Wishlist w JOIN FETCH w.owner LEFT JOIN FETCH w.items WHERE w.owner.id = :ownerId ORDER BY w.id DESC")
    List<Wishlist> findAllByOwnerIdWithItems(@Param("ownerId") Long ownerId);

    @Query("SELECT w FROM Wishlist w JOIN FETCH w.owner LEFT JOIN FETCH w.items WHERE w.id = :id")
    Optional<Wishlist> findByIdWithOwnerAndItems(@Param("id") Long id);
}

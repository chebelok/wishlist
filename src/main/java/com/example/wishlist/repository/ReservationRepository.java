package com.example.wishlist.repository;

import com.example.wishlist.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    boolean existsByItemId(Long itemId);

    Optional<Reservation> findByItemId(Long itemId);

    @Query("SELECT r FROM Reservation r JOIN FETCH r.reservedBy WHERE r.item.id IN :itemIds")
    List<Reservation> findAllByItemIdIn(@Param("itemIds") Collection<Long> itemIds);

    @Query("""
            SELECT r FROM Reservation r
            JOIN FETCH r.item i
            JOIN FETCH i.wishlist w
            JOIN FETCH w.owner
            JOIN FETCH r.reservedBy
            WHERE r.reservedBy.id = :userId
            ORDER BY r.reservedAt DESC
            """)
    List<Reservation> findAllByReservedByIdWithDetails(@Param("userId") Long userId);
}

package com.example.wishlist.repository;

import com.example.wishlist.entity.Friendship;
import com.example.wishlist.entity.FriendshipStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FriendshipRepository extends JpaRepository<Friendship, Long> {

    @Query("""
            SELECT f FROM Friendship f
            JOIN FETCH f.requester
            JOIN FETCH f.addressee
            WHERE (f.requester.id = :userA AND f.addressee.id = :userB)
               OR (f.requester.id = :userB AND f.addressee.id = :userA)
            """)
    Optional<Friendship> findBetweenUsers(@Param("userA") Long userA, @Param("userB") Long userB);

    @Query("""
            SELECT COUNT(f) > 0 FROM Friendship f
            WHERE f.status = :status
              AND ((f.requester.id = :userA AND f.addressee.id = :userB)
                OR (f.requester.id = :userB AND f.addressee.id = :userA))
            """)
    boolean existsBetweenUsersWithStatus(
            @Param("userA") Long userA,
            @Param("userB") Long userB,
            @Param("status") FriendshipStatus status
    );

    @Query("""
            SELECT f FROM Friendship f
            JOIN FETCH f.requester
            JOIN FETCH f.addressee
            WHERE f.status = :status
              AND (f.requester.id = :userId OR f.addressee.id = :userId)
            ORDER BY f.createdAt DESC
            """)
    List<Friendship> findAllForUserByStatus(@Param("userId") Long userId, @Param("status") FriendshipStatus status);

    @Query("""
            SELECT f FROM Friendship f
            JOIN FETCH f.requester
            JOIN FETCH f.addressee
            WHERE f.addressee.id = :userId AND f.status = 'PENDING'
            ORDER BY f.createdAt DESC
            """)
    List<Friendship> findIncomingPendingRequests(@Param("userId") Long userId);

    @Query("""
            SELECT f FROM Friendship f
            JOIN FETCH f.requester
            JOIN FETCH f.addressee
            WHERE f.requester.id = :userId AND f.status = 'PENDING'
            ORDER BY f.createdAt DESC
            """)
    List<Friendship> findOutgoingPendingRequests(@Param("userId") Long userId);
}

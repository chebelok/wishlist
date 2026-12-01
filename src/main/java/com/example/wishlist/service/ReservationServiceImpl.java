package com.example.wishlist.service;

import com.example.wishlist.dto.ReservationDTO;
import com.example.wishlist.entity.FriendshipStatus;
import com.example.wishlist.entity.Reservation;
import com.example.wishlist.entity.User;
import com.example.wishlist.entity.WishlistItem;
import com.example.wishlist.exception.BadRequestException;
import com.example.wishlist.exception.ConflictException;
import com.example.wishlist.exception.ForbiddenException;
import com.example.wishlist.exception.ResourceNotFoundException;
import com.example.wishlist.repository.FriendshipRepository;
import com.example.wishlist.repository.ReservationRepository;
import com.example.wishlist.repository.WishlistItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final WishlistItemRepository wishlistItemRepository;
    private final FriendshipRepository friendshipRepository;
    private final UserService userService;

    @Override
    @Transactional
    public ReservationDTO reserveItem(String currentUsername, Long itemId) {
        User currentUser = userService.getByUsername(currentUsername);
        WishlistItem item = wishlistItemRepository.findByIdWithWishlistAndOwner(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Wishlist item not found: " + itemId));

        User owner = item.getWishlist().getOwner();
        if (owner.getId().equals(currentUser.getId())) {
            throw new BadRequestException("You cannot reserve items from your own wishlist");
        }

        boolean areFriends = friendshipRepository.existsBetweenUsersWithStatus(
                currentUser.getId(), owner.getId(), FriendshipStatus.ACCEPTED
        );
        if (!areFriends) {
            throw new ForbiddenException("You must be friends with " + owner.getUsername() + " to reserve their items");
        }

        if (reservationRepository.existsByItemId(itemId)) {
            throw new ConflictException("This item is already reserved");
        }

        Reservation reservation = new Reservation();
        reservation.setItem(item);
        reservation.setReservedBy(currentUser);

        try {
            Reservation saved = reservationRepository.saveAndFlush(reservation);
            return toDto(saved);
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException("This item is already reserved");
        }
    }

    @Override
    @Transactional
    public void cancelReservation(String currentUsername, Long itemId) {
        User currentUser = userService.getByUsername(currentUsername);
        Reservation reservation = reservationRepository.findByItemId(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("No reservation found for item: " + itemId));

        if (!reservation.getReservedBy().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("Only the user who reserved this item can cancel the reservation");
        }

        WishlistItem item = reservation.getItem();
        if (item != null) {
            item.setReservation(null);
        }
        reservationRepository.delete(reservation);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationDTO> getMyReservations(String currentUsername) {
        User currentUser = userService.getByUsername(currentUsername);
        return reservationRepository.findAllByReservedByIdWithDetails(currentUser.getId()).stream()
                .map(this::toDto)
                .toList();
    }

    private ReservationDTO toDto(Reservation r) {
        WishlistItem item = r.getItem();
        return new ReservationDTO(
                r.getId(),
                item.getId(),
                item.getName(),
                item.getUrl(),
                item.getWishlist().getId(),
                item.getWishlist().getTitle(),
                item.getWishlist().getOwner().getUsername(),
                r.getReservedBy().getUsername(),
                r.getReservedAt()
        );
    }
}

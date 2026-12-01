package com.example.wishlist.service;

import com.example.wishlist.dto.WishlistDTO;
import com.example.wishlist.dto.WishlistItemDTO;
import com.example.wishlist.dto.WishlistItemRequest;
import com.example.wishlist.dto.WishlistRequest;
import com.example.wishlist.entity.FriendshipStatus;
import com.example.wishlist.entity.Reservation;
import com.example.wishlist.entity.User;
import com.example.wishlist.entity.Wishlist;
import com.example.wishlist.entity.WishlistItem;
import com.example.wishlist.exception.ForbiddenException;
import com.example.wishlist.exception.ResourceNotFoundException;
import com.example.wishlist.repository.FriendshipRepository;
import com.example.wishlist.repository.ReservationRepository;
import com.example.wishlist.repository.WishlistItemRepository;
import com.example.wishlist.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WishlistServiceImpl implements WishlistService {

    private final WishlistRepository wishlistRepository;
    private final WishlistItemRepository wishlistItemRepository;
    private final ReservationRepository reservationRepository;
    private final FriendshipRepository friendshipRepository;
    private final UserService userService;

    @Override
    @Transactional(readOnly = true)
    public List<WishlistDTO> getMyWishlists(String username) {
        User user = userService.getByUsername(username);
        List<Wishlist> wishlists = wishlistRepository.findAllByOwnerIdWithItems(user.getId());
        return mapWishlists(wishlists, user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WishlistDTO> getFriendWishlists(String viewerUsername, String friendUsername) {
        User viewer = userService.getByUsername(viewerUsername);
        User owner = userService.getByUsername(friendUsername);

        if (!viewer.getId().equals(owner.getId()) && !areFriends(viewer.getId(), owner.getId())) {
            throw new ForbiddenException("You must be friends with " + owner.getUsername() + " to view their wishlists");
        }

        List<Wishlist> wishlists = wishlistRepository.findAllByOwnerIdWithItems(owner.getId());
        return mapWishlists(wishlists, viewer);
    }

    @Override
    @Transactional(readOnly = true)
    public WishlistDTO getWishlist(String viewerUsername, Long wishlistId) {
        User viewer = userService.getByUsername(viewerUsername);
        Wishlist wishlist = wishlistRepository.findByIdWithOwnerAndItems(wishlistId)
                .orElseThrow(() -> new ResourceNotFoundException("Wishlist not found: " + wishlistId));

        boolean isOwner = wishlist.getOwner().getId().equals(viewer.getId());
        if (!isOwner && !areFriends(viewer.getId(), wishlist.getOwner().getId())) {
            throw new ForbiddenException("You do not have permission to view this wishlist");
        }

        Map<Long, Reservation> reservationMap = loadReservationsForItems(wishlist.getItems(), isOwner);
        return toWishlistDto(wishlist, viewer, reservationMap);
    }

    @Override
    @Transactional
    public WishlistDTO createWishlist(String username, WishlistRequest request) {
        User owner = userService.getByUsername(username);

        Wishlist wishlist = new Wishlist();
        wishlist.setOwner(owner);
        wishlist.setTitle(request.title().trim());
        wishlist.setDescription(trimToNull(request.description()));

        Wishlist saved = wishlistRepository.save(wishlist);
        return toWishlistDto(saved, owner, Collections.emptyMap());
    }

    @Override
    @Transactional
    public WishlistDTO updateWishlist(String username, Long wishlistId, WishlistRequest request) {
        User user = userService.getByUsername(username);
        Wishlist wishlist = getOwnedWishlist(user, wishlistId);

        wishlist.setTitle(request.title().trim());
        wishlist.setDescription(trimToNull(request.description()));

        Wishlist saved = wishlistRepository.save(wishlist);
        return toWishlistDto(saved, user, Collections.emptyMap());
    }

    @Override
    @Transactional
    public void deleteWishlist(String username, Long wishlistId) {
        User user = userService.getByUsername(username);
        Wishlist wishlist = getOwnedWishlist(user, wishlistId);
        wishlistRepository.delete(wishlist);
    }

    @Override
    @Transactional
    public WishlistItemDTO addItem(String username, Long wishlistId, WishlistItemRequest request) {
        User user = userService.getByUsername(username);
        Wishlist wishlist = getOwnedWishlist(user, wishlistId);

        WishlistItem item = new WishlistItem();
        item.setName(request.name().trim());
        item.setUrl(trimToNull(request.url()));
        item.setDescription(trimToNull(request.description()));

        wishlist.addItem(item);
        WishlistItem saved = wishlistItemRepository.save(item);
        return toItemDto(saved, true, null, user);
    }

    @Override
    @Transactional
    public WishlistItemDTO updateItem(String username, Long wishlistId, Long itemId, WishlistItemRequest request) {
        User user = userService.getByUsername(username);
        WishlistItem item = getOwnedItem(user, wishlistId, itemId);

        item.setName(request.name().trim());
        item.setUrl(trimToNull(request.url()));
        item.setDescription(trimToNull(request.description()));

        WishlistItem saved = wishlistItemRepository.save(item);
        return toItemDto(saved, true, null, user);
    }

    @Override
    @Transactional
    public void deleteItem(String username, Long wishlistId, Long itemId) {
        User user = userService.getByUsername(username);
        WishlistItem item = getOwnedItem(user, wishlistId, itemId);
        item.getWishlist().removeItem(item);
        wishlistItemRepository.delete(item);
    }

    private Wishlist getOwnedWishlist(User user, Long wishlistId) {
        Wishlist wishlist = wishlistRepository.findByIdWithOwnerAndItems(wishlistId)
                .orElseThrow(() -> new ResourceNotFoundException("Wishlist not found: " + wishlistId));
        if (!wishlist.getOwner().getId().equals(user.getId())) {
            throw new ForbiddenException("Only the owner can modify this wishlist");
        }
        return wishlist;
    }

    private WishlistItem getOwnedItem(User user, Long wishlistId, Long itemId) {
        WishlistItem item = wishlistItemRepository.findByIdWithWishlistAndOwner(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Wishlist item not found: " + itemId));
        if (!item.getWishlist().getId().equals(wishlistId)) {
            throw new ResourceNotFoundException("Item " + itemId + " does not belong to wishlist " + wishlistId);
        }
        if (!item.getWishlist().getOwner().getId().equals(user.getId())) {
            throw new ForbiddenException("Only the owner can modify items in this wishlist");
        }
        return item;
    }

    private boolean areFriends(Long userA, Long userB) {
        return friendshipRepository.existsBetweenUsersWithStatus(userA, userB, FriendshipStatus.ACCEPTED);
    }

    private List<WishlistDTO> mapWishlists(List<Wishlist> wishlists, User viewer) {
        List<WishlistItem> allItems = wishlists.stream()
                .filter(w -> !w.getOwner().getId().equals(viewer.getId()))
                .flatMap(w -> w.getItems().stream())
                .toList();

        Map<Long, Reservation> reservationMap = loadReservationsForItems(allItems, false);

        return wishlists.stream()
                .map(w -> toWishlistDto(w, viewer, reservationMap))
                .toList();
    }

    private Map<Long, Reservation> loadReservationsForItems(List<WishlistItem> items, boolean isOwner) {
        if (isOwner || items.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Long> itemIds = items.stream().map(WishlistItem::getId).toList();
        return reservationRepository.findAllByItemIdIn(itemIds).stream()
                .collect(Collectors.toMap(r -> r.getItem().getId(), Function.identity()));
    }

    private WishlistDTO toWishlistDto(Wishlist wishlist, User viewer, Map<Long, Reservation> reservationMap) {
        boolean ownedByMe = wishlist.getOwner().getId().equals(viewer.getId());
        List<WishlistItemDTO> itemDtos = wishlist.getItems().stream()
                .map(item -> toItemDto(item, ownedByMe, reservationMap.get(item.getId()), viewer))
                .toList();

        return new WishlistDTO(
                wishlist.getId(),
                wishlist.getOwner().getId(),
                wishlist.getOwner().getUsername(),
                wishlist.getTitle(),
                wishlist.getDescription(),
                ownedByMe,
                itemDtos
        );
    }

    private WishlistItemDTO toItemDto(WishlistItem item, boolean ownedByMe, Reservation reservation, User viewer) {
        // Keep reservations hidden from the wishlist owner to preserve gift surprises
        Boolean reserved = ownedByMe ? null : (reservation != null);
        boolean reservedByMe = !ownedByMe && reservation != null
                && reservation.getReservedBy().getId().equals(viewer.getId());

        return new WishlistItemDTO(
                item.getId(),
                item.getWishlist().getId(),
                item.getName(),
                item.getUrl(),
                item.getDescription(),
                reserved,
                reservedByMe
        );
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}

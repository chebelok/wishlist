package com.example.wishlist;

import com.example.wishlist.dto.*;
import com.example.wishlist.exception.BadRequestException;
import com.example.wishlist.exception.ConflictException;
import com.example.wishlist.exception.ForbiddenException;
import com.example.wishlist.service.FriendshipService;
import com.example.wishlist.service.ReservationService;
import com.example.wishlist.service.UserService;
import com.example.wishlist.service.WishlistService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class WishListIntegrationTests {

    @Autowired
    private UserService userService;

    @Autowired
    private WishlistService wishlistService;

    @Autowired
    private FriendshipService friendshipService;

    @Autowired
    private ReservationService reservationService;

    @Test
    void fullWishlistFriendshipAndReservationFlow() {
        // 1. Register users
        UserDTO alice = userService.register(new RegisterRequest("alice", "alice@example.com", "secret123"));
        UserDTO bob = userService.register(new RegisterRequest("bob", "bob@example.com", "secret123"));
        UserDTO charlie = userService.register(new RegisterRequest("charlie", "charlie@example.com", "secret123"));

        assertThat(alice.username()).isEqualTo("alice");
        assertThatThrownBy(() -> userService.register(new RegisterRequest("alice", "other@example.com", "secret123")))
                .isInstanceOf(ConflictException.class);

        // 2. Alice creates a wishlist and adds an item
        WishlistDTO wishlist = wishlistService.createWishlist("alice", new WishlistRequest("Birthday 2026", "Gift ideas"));
        WishlistItemDTO item = wishlistService.addItem(
                "alice",
                wishlist.id(),
                new WishlistItemRequest("Mechanical Keyboard", "https://example.com/kb", "Tactile switches")
        );

        assertThat(item.name()).isEqualTo("Mechanical Keyboard");
        assertThat(item.reserved()).isNull(); // hidden from owner

        // Update wishlist & item
        WishlistDTO updatedWishlist = wishlistService.updateWishlist("alice", wishlist.id(), new WishlistRequest("Birthday Wishlist", "Updated"));
        assertThat(updatedWishlist.title()).isEqualTo("Birthday Wishlist");

        WishlistItemDTO updatedItem = wishlistService.updateItem(
                "alice",
                wishlist.id(),
                item.id(),
                new WishlistItemRequest("Mechanical Keyboard Pro", "https://example.com/kb", "Brown switches")
        );
        assertThat(updatedItem.name()).isEqualTo("Mechanical Keyboard Pro");

        // 3. Non-friend Bob cannot view or book Alice's wishlist
        assertThatThrownBy(() -> wishlistService.getWishlist("bob", wishlist.id()))
                .isInstanceOf(ForbiddenException.class);
        assertThatThrownBy(() -> reservationService.reserveItem("bob", item.id()))
                .isInstanceOf(ForbiddenException.class);

        // 4. Bob and Charlie become friends with Alice
        FriendshipDTO bobReq = friendshipService.sendRequest("bob", "alice");
        friendshipService.acceptRequest("alice", bobReq.id());

        FriendshipDTO charlieReq = friendshipService.sendRequest("charlie", "alice@example.com");
        friendshipService.acceptRequest("alice", charlieReq.id());

        assertThat(friendshipService.getAcceptedFriends("alice")).hasSize(2);

        // 5. Alice cannot book her own item
        assertThatThrownBy(() -> reservationService.reserveItem("alice", item.id()))
                .isInstanceOf(BadRequestException.class);

        // 6. Bob books the item
        ReservationDTO reservation = reservationService.reserveItem("bob", item.id());
        assertThat(reservation.itemName()).isEqualTo("Mechanical Keyboard Pro");
        assertThat(reservation.reservedByUsername()).isEqualTo("bob");

        // Owner still sees reserved == null (gift surprise preserved)
        WishlistDTO ownerView = wishlistService.getWishlist("alice", wishlist.id());
        assertThat(ownerView.items().getFirst().reserved()).isNull();
        assertThat(ownerView.items().getFirst().reservedByMe()).isFalse();

        // Bob sees reserved == true and reservedByMe == true
        WishlistDTO bobView = wishlistService.getWishlist("bob", wishlist.id());
        assertThat(bobView.items().getFirst().reserved()).isTrue();
        assertThat(bobView.items().getFirst().reservedByMe()).isTrue();

        // Charlie sees reserved == true and reservedByMe == false, and cannot double-book
        WishlistDTO charlieView = wishlistService.getWishlist("charlie", wishlist.id());
        assertThat(charlieView.items().getFirst().reserved()).isTrue();
        assertThat(charlieView.items().getFirst().reservedByMe()).isFalse();

        assertThatThrownBy(() -> reservationService.reserveItem("charlie", item.id()))
                .isInstanceOf(ConflictException.class);

        // Charlie cannot cancel Bob's reservation
        assertThatThrownBy(() -> reservationService.cancelReservation("charlie", item.id()))
                .isInstanceOf(ForbiddenException.class);

        // Bob checks his reservations and cancels it
        List<ReservationDTO> bobReservations = reservationService.getMyReservations("bob");
        assertThat(bobReservations).hasSize(1);

        reservationService.cancelReservation("bob", item.id());
        assertThat(reservationService.getMyReservations("bob")).isEmpty();

        // 7. Bob cannot edit or delete Alice's wishlist/items
        assertThatThrownBy(() -> wishlistService.deleteWishlist("bob", wishlist.id()))
                .isInstanceOf(ForbiddenException.class);

        // Alice deletes item and wishlist
        wishlistService.deleteItem("alice", wishlist.id(), item.id());
        wishlistService.deleteWishlist("alice", wishlist.id());
        assertThat(wishlistService.getMyWishlists("alice")).isEmpty();
    }
}

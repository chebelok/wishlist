package com.example.wishlist.controller;

import com.example.wishlist.dto.RegisterRequest;
import com.example.wishlist.dto.WishlistDTO;
import com.example.wishlist.dto.WishlistItemRequest;
import com.example.wishlist.dto.WishlistRequest;
import com.example.wishlist.service.FriendshipService;
import com.example.wishlist.service.ReservationService;
import com.example.wishlist.service.UserService;
import com.example.wishlist.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class WebController {

    private final UserService userService;
    private final WishlistService wishlistService;
    private final FriendshipService friendshipService;
    private final ReservationService reservationService;
    private final MessageSource messageSource;

    private String msg(String code) {
        return messageSource.getMessage(code, null, LocaleContextHolder.getLocale());
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/wishlists";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String register(
            @RequestParam String username,
            @RequestParam String email,
            @RequestParam String password,
            RedirectAttributes redirectAttributes
    ) {
        try {
            if (username == null || username.trim().length() < 3) {
                throw new IllegalArgumentException(msg("flash.usernameTooShort"));
            }
            if (password == null || password.length() < 6) {
                throw new IllegalArgumentException(msg("flash.passwordTooShort"));
            }
            userService.register(new RegisterRequest(username, email, password));
            redirectAttributes.addFlashAttribute("success", msg("flash.accountCreated"));
            return "redirect:/login";
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/register";
        }
    }

    @GetMapping("/wishlists")
    public String myWishlists(Authentication auth, Model model) {
        model.addAttribute("currentUser", auth.getName());
        model.addAttribute("wishlists", wishlistService.getMyWishlists(auth.getName()));
        return "wishlists";
    }

    @PostMapping("/wishlists")
    public String createWishlist(
            @RequestParam String title,
            @RequestParam(required = false) String description,
            Authentication auth,
            RedirectAttributes redirectAttributes
    ) {
        try {
            WishlistDTO created = wishlistService.createWishlist(auth.getName(), new WishlistRequest(title, description));
            redirectAttributes.addFlashAttribute("success", msg("flash.wishlistCreated"));
            return "redirect:/wishlists/" + created.id();
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/wishlists";
        }
    }

    @GetMapping("/wishlists/{wishlistId}")
    public String wishlistDetail(@PathVariable Long wishlistId, Authentication auth, Model model, RedirectAttributes redirectAttributes) {
        try {
            WishlistDTO wishlist = wishlistService.getWishlist(auth.getName(), wishlistId);
            model.addAttribute("currentUser", auth.getName());
            model.addAttribute("wishlist", wishlist);
            return "wishlist-detail";
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/wishlists";
        }
    }

    @PostMapping("/wishlists/{wishlistId}/update")
    public String updateWishlist(
            @PathVariable Long wishlistId,
            @RequestParam String title,
            @RequestParam(required = false) String description,
            Authentication auth,
            RedirectAttributes redirectAttributes
    ) {
        try {
            wishlistService.updateWishlist(auth.getName(), wishlistId, new WishlistRequest(title, description));
            redirectAttributes.addFlashAttribute("success", msg("flash.wishlistUpdated"));
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/wishlists/" + wishlistId;
    }

    @PostMapping("/wishlists/{wishlistId}/delete")
    public String deleteWishlist(@PathVariable Long wishlistId, Authentication auth, RedirectAttributes redirectAttributes) {
        try {
            wishlistService.deleteWishlist(auth.getName(), wishlistId);
            redirectAttributes.addFlashAttribute("success", msg("flash.wishlistDeleted"));
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/wishlists";
    }

    @PostMapping("/wishlists/{wishlistId}/items")
    public String addItem(
            @PathVariable Long wishlistId,
            @RequestParam String name,
            @RequestParam(required = false) String url,
            @RequestParam(required = false) String description,
            Authentication auth,
            RedirectAttributes redirectAttributes
    ) {
        try {
            wishlistService.addItem(auth.getName(), wishlistId, new WishlistItemRequest(name, url, description));
            redirectAttributes.addFlashAttribute("success", msg("flash.itemAdded"));
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/wishlists/" + wishlistId;
    }

    @PostMapping("/wishlists/{wishlistId}/items/{itemId}/update")
    public String updateItem(
            @PathVariable Long wishlistId,
            @PathVariable Long itemId,
            @RequestParam String name,
            @RequestParam(required = false) String url,
            @RequestParam(required = false) String description,
            Authentication auth,
            RedirectAttributes redirectAttributes
    ) {
        try {
            wishlistService.updateItem(auth.getName(), wishlistId, itemId, new WishlistItemRequest(name, url, description));
            redirectAttributes.addFlashAttribute("success", msg("flash.itemUpdated"));
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/wishlists/" + wishlistId;
    }

    @PostMapping("/wishlists/{wishlistId}/items/{itemId}/delete")
    public String deleteItem(
            @PathVariable Long wishlistId,
            @PathVariable Long itemId,
            Authentication auth,
            RedirectAttributes redirectAttributes
    ) {
        try {
            wishlistService.deleteItem(auth.getName(), wishlistId, itemId);
            redirectAttributes.addFlashAttribute("success", msg("flash.itemRemoved"));
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/wishlists/" + wishlistId;
    }

    @PostMapping("/wishlists/{wishlistId}/items/{itemId}/reserve")
    public String reserveItem(
            @PathVariable Long wishlistId,
            @PathVariable Long itemId,
            Authentication auth,
            RedirectAttributes redirectAttributes
    ) {
        try {
            reservationService.reserveItem(auth.getName(), itemId);
            redirectAttributes.addFlashAttribute("success", msg("flash.giftReserved"));
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/wishlists/" + wishlistId;
    }

    @PostMapping("/wishlists/{wishlistId}/items/{itemId}/unreserve")
    public String unreserveItem(
            @PathVariable Long wishlistId,
            @PathVariable Long itemId,
            @RequestParam(defaultValue = "wishlist") String redirectTo,
            Authentication auth,
            RedirectAttributes redirectAttributes
    ) {
        try {
            reservationService.cancelReservation(auth.getName(), itemId);
            redirectAttributes.addFlashAttribute("success", msg("flash.reservationCancelled"));
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        if ("reservations".equals(redirectTo)) {
            return "redirect:/reservations";
        }
        return "redirect:/wishlists/" + wishlistId;
    }

    @GetMapping("/friends")
    public String friendsPage(Authentication auth, Model model) {
        model.addAttribute("currentUser", auth.getName());
        model.addAttribute("friendships", friendshipService.getAcceptedFriendships(auth.getName()));
        model.addAttribute("incomingRequests", friendshipService.getIncomingRequests(auth.getName()));
        model.addAttribute("outgoingRequests", friendshipService.getOutgoingRequests(auth.getName()));
        return "friends";
    }

    @PostMapping("/friends/request")
    public String sendFriendRequest(
            @RequestParam String usernameOrEmail,
            Authentication auth,
            RedirectAttributes redirectAttributes
    ) {
        try {
            friendshipService.sendRequest(auth.getName(), usernameOrEmail);
            redirectAttributes.addFlashAttribute("success", msg("flash.friendRequestSent"));
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/friends";
    }

    @PostMapping("/friends/{friendshipId}/accept")
    public String acceptFriendRequest(
            @PathVariable Long friendshipId,
            Authentication auth,
            RedirectAttributes redirectAttributes
    ) {
        try {
            friendshipService.acceptRequest(auth.getName(), friendshipId);
            redirectAttributes.addFlashAttribute("success", msg("flash.friendRequestAccepted"));
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/friends";
    }

    @PostMapping("/friends/{friendshipId}/remove")
    public String removeFriend(
            @PathVariable Long friendshipId,
            Authentication auth,
            RedirectAttributes redirectAttributes
    ) {
        try {
            friendshipService.removeOrDecline(auth.getName(), friendshipId);
            redirectAttributes.addFlashAttribute("success", msg("flash.friendshipUpdated"));
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/friends";
    }

    @GetMapping("/friends/{username}/wishlists")
    public String friendWishlists(
            @PathVariable String username,
            Authentication auth,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        try {
            model.addAttribute("currentUser", auth.getName());
            model.addAttribute("friendUsername", username);
            model.addAttribute("wishlists", wishlistService.getFriendWishlists(auth.getName(), username));
            return "friend-wishlists";
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/friends";
        }
    }

    @GetMapping("/reservations")
    public String myReservations(Authentication auth, Model model) {
        model.addAttribute("currentUser", auth.getName());
        model.addAttribute("reservations", reservationService.getMyReservations(auth.getName()));
        return "reservations";
    }
}

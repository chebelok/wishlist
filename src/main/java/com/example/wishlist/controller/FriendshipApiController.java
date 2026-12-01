package com.example.wishlist.controller;

import com.example.wishlist.dto.FriendRequest;
import com.example.wishlist.dto.FriendshipDTO;
import com.example.wishlist.dto.UserDTO;
import com.example.wishlist.service.FriendshipService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/friends")
@RequiredArgsConstructor
public class FriendshipApiController {

    private final FriendshipService friendshipService;

    @GetMapping
    public List<UserDTO> getAcceptedFriends(Authentication authentication) {
        return friendshipService.getAcceptedFriends(authentication.getName());
    }

    @GetMapping("/requests/incoming")
    public List<FriendshipDTO> getIncomingRequests(Authentication authentication) {
        return friendshipService.getIncomingRequests(authentication.getName());
    }

    @GetMapping("/requests/outgoing")
    public List<FriendshipDTO> getOutgoingRequests(Authentication authentication) {
        return friendshipService.getOutgoingRequests(authentication.getName());
    }

    @PostMapping("/requests")
    @ResponseStatus(HttpStatus.CREATED)
    public FriendshipDTO sendRequest(@Valid @RequestBody FriendRequest request, Authentication authentication) {
        return friendshipService.sendRequest(authentication.getName(), request.usernameOrEmail());
    }

    @PostMapping("/requests/{friendshipId}/accept")
    public FriendshipDTO acceptRequest(@PathVariable Long friendshipId, Authentication authentication) {
        return friendshipService.acceptRequest(authentication.getName(), friendshipId);
    }

    @DeleteMapping("/{friendshipId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeOrDecline(@PathVariable Long friendshipId, Authentication authentication) {
        friendshipService.removeOrDecline(authentication.getName(), friendshipId);
    }
}

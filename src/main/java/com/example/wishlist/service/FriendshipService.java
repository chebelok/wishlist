package com.example.wishlist.service;

import com.example.wishlist.dto.FriendshipDTO;
import com.example.wishlist.dto.UserDTO;

import java.util.List;

public interface FriendshipService {
    FriendshipDTO sendRequest(String requesterUsername, String targetUsernameOrEmail);

    FriendshipDTO acceptRequest(String currentUsername, Long friendshipId);

    void removeOrDecline(String currentUsername, Long friendshipId);

    List<UserDTO> getAcceptedFriends(String currentUsername);

    List<FriendshipDTO> getAcceptedFriendships(String currentUsername);

    List<FriendshipDTO> getIncomingRequests(String currentUsername);

    List<FriendshipDTO> getOutgoingRequests(String currentUsername);
}

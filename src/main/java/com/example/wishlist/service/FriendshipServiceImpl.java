package com.example.wishlist.service;

import com.example.wishlist.dto.FriendshipDTO;
import com.example.wishlist.dto.UserDTO;
import com.example.wishlist.entity.Friendship;
import com.example.wishlist.entity.FriendshipStatus;
import com.example.wishlist.entity.User;
import com.example.wishlist.exception.BadRequestException;
import com.example.wishlist.exception.ConflictException;
import com.example.wishlist.exception.ForbiddenException;
import com.example.wishlist.exception.ResourceNotFoundException;
import com.example.wishlist.repository.FriendshipRepository;
import com.example.wishlist.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FriendshipServiceImpl implements FriendshipService {

    private final FriendshipRepository friendshipRepository;
    private final UserRepository userRepository;
    private final UserService userService;

    @Override
    @Transactional
    public FriendshipDTO sendRequest(String requesterUsername, String targetUsernameOrEmail) {
        User requester = userService.getByUsername(requesterUsername);
        String lookup = targetUsernameOrEmail.trim();

        User addressee = userRepository.findByUsernameOrEmail(lookup, lookup.toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + lookup));

        if (requester.getId().equals(addressee.getId())) {
            throw new BadRequestException("You cannot send a friend request to yourself");
        }

        friendshipRepository.findBetweenUsers(requester.getId(), addressee.getId())
                .ifPresent(existing -> {
                    if (existing.getStatus() == FriendshipStatus.ACCEPTED) {
                        throw new ConflictException("You are already friends with " + addressee.getUsername());
                    }
                    if (existing.getStatus() == FriendshipStatus.PENDING) {
                        throw new ConflictException("A pending friend request already exists with " + addressee.getUsername());
                    }
                    throw new ForbiddenException("Cannot send a friend request to this user");
                });

        Friendship friendship = new Friendship();
        friendship.setRequester(requester);
        friendship.setAddressee(addressee);
        friendship.setStatus(FriendshipStatus.PENDING);

        return toDto(friendshipRepository.save(friendship));
    }

    @Override
    @Transactional
    public FriendshipDTO acceptRequest(String currentUsername, Long friendshipId) {
        User currentUser = userService.getByUsername(currentUsername);
        Friendship friendship = friendshipRepository.findById(friendshipId)
                .orElseThrow(() -> new ResourceNotFoundException("Friend request not found: " + friendshipId));

        if (!friendship.getAddressee().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("Only the recipient can accept this friend request");
        }
        if (friendship.getStatus() != FriendshipStatus.PENDING) {
            throw new ConflictException("This friend request is no longer pending");
        }

        friendship.setStatus(FriendshipStatus.ACCEPTED);
        return toDto(friendshipRepository.save(friendship));
    }

    @Override
    @Transactional
    public void removeOrDecline(String currentUsername, Long friendshipId) {
        User currentUser = userService.getByUsername(currentUsername);
        Friendship friendship = friendshipRepository.findById(friendshipId)
                .orElseThrow(() -> new ResourceNotFoundException("Friendship not found: " + friendshipId));

        boolean isParticipant = friendship.getRequester().getId().equals(currentUser.getId())
                || friendship.getAddressee().getId().equals(currentUser.getId());
        if (!isParticipant) {
            throw new ForbiddenException("You are not part of this friendship");
        }

        friendshipRepository.delete(friendship);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDTO> getAcceptedFriends(String currentUsername) {
        User currentUser = userService.getByUsername(currentUsername);
        return friendshipRepository.findAllForUserByStatus(currentUser.getId(), FriendshipStatus.ACCEPTED).stream()
                .map(f -> f.getRequester().getId().equals(currentUser.getId()) ? f.getAddressee() : f.getRequester())
                .map(u -> new UserDTO(u.getId(), u.getUsername(), u.getEmail()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<FriendshipDTO> getAcceptedFriendships(String currentUsername) {
        User currentUser = userService.getByUsername(currentUsername);
        return friendshipRepository.findAllForUserByStatus(currentUser.getId(), FriendshipStatus.ACCEPTED).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<FriendshipDTO> getIncomingRequests(String currentUsername) {
        User currentUser = userService.getByUsername(currentUsername);
        return friendshipRepository.findIncomingPendingRequests(currentUser.getId()).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<FriendshipDTO> getOutgoingRequests(String currentUsername) {
        User currentUser = userService.getByUsername(currentUsername);
        return friendshipRepository.findOutgoingPendingRequests(currentUser.getId()).stream()
                .map(this::toDto)
                .toList();
    }

    private FriendshipDTO toDto(Friendship f) {
        return new FriendshipDTO(
                f.getId(),
                f.getRequester().getId(),
                f.getRequester().getUsername(),
                f.getAddressee().getId(),
                f.getAddressee().getUsername(),
                f.getStatus(),
                f.getCreatedAt()
        );
    }
}

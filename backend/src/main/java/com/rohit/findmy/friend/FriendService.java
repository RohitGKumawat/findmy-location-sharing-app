package com.rohit.findmy.friend;

import com.rohit.findmy.common.ApiException;
import com.rohit.findmy.domain.FriendshipStatus;
import com.rohit.findmy.dto.Dtos.FriendResponse;
import com.rohit.findmy.user.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class FriendService {
    private final FriendshipRepository friendships;
    private final UserRepository users;
    private final UserService userService;

    public FriendService(FriendshipRepository friendships, UserRepository users, UserService userService) {
        this.friendships = friendships;
        this.users = users;
        this.userService = userService;
    }

    @Transactional
    public FriendResponse invite(AppUser me, String email) {
        AppUser other = users.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        if (me.getId().equals(other.getId())) throw new ApiException(HttpStatus.BAD_REQUEST, "You cannot invite yourself");
        friendships.findBetween(me.getId(), other.getId()).ifPresent(f -> {
            throw new ApiException(HttpStatus.CONFLICT, "Friendship already exists");
        });
        Friendship f = new Friendship();
        f.setRequester(me);
        f.setReceiver(other);
        f.setStatus(FriendshipStatus.PENDING);
        friendships.save(f);
        return response(f, other);
    }

    @Transactional(readOnly = true)
    public List<FriendResponse> accepted(AppUser me) {
        return friendships.findByUserAndStatus(me.getId(), FriendshipStatus.ACCEPTED).stream()
                .map(f -> response(f, other(f, me)))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<FriendResponse> pending(AppUser me) {
        return friendships.findPendingReceived(me.getId()).stream()
                .map(f -> response(f, f.getRequester()))
                .toList();
    }

    @Transactional
    public FriendResponse accept(AppUser me, UUID id) {
        Friendship f = friendships.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Invite not found"));
        if (!f.getReceiver().getId().equals(me.getId())) throw new ApiException(HttpStatus.FORBIDDEN, "Only receiver can accept");
        f.setStatus(FriendshipStatus.ACCEPTED);
        f.setRespondedAt(Instant.now());
        return response(f, f.getRequester());
    }

    @Transactional
    public FriendResponse reject(AppUser me, UUID id) {
        Friendship f = friendships.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Invite not found"));
        if (!f.getReceiver().getId().equals(me.getId())) throw new ApiException(HttpStatus.FORBIDDEN, "Only receiver can reject");
        f.setStatus(FriendshipStatus.REJECTED);
        f.setRespondedAt(Instant.now());
        return response(f, f.getRequester());
    }

    @Transactional
    public FriendResponse block(AppUser me, UUID userId) {
        AppUser other = userService.byId(userId);
        Friendship f = friendships.findBetween(me.getId(), userId).orElseGet(() -> {
            Friendship nf = new Friendship();
            nf.setRequester(me);
            nf.setReceiver(other);
            return nf;
        });
        f.setStatus(FriendshipStatus.BLOCKED);
        f.setRespondedAt(Instant.now());
        friendships.save(f);
        return response(f, other);
    }

    public boolean accepted(UUID a, UUID b) {
        return friendships.findBetween(a, b).map(f -> f.getStatus() == FriendshipStatus.ACCEPTED).orElse(false);
    }

    private AppUser other(Friendship f, AppUser me) {
        return f.getRequester().getId().equals(me.getId()) ? f.getReceiver() : f.getRequester();
    }

    private FriendResponse response(Friendship f, AppUser u) {
        return new FriendResponse(f.getId(), u.getId(), u.getEmail(), u.getDisplayName(), u.getAvatarUrl(),
                f.getStatus(), u.getLastSeenAt(), userService.online(u));
    }
}

package com.rohit.findmy.sharing;

import com.rohit.findmy.common.ApiException;
import com.rohit.findmy.domain.SharingDuration;
import com.rohit.findmy.dto.Dtos.SharingResponse;
import com.rohit.findmy.friend.FriendService;
import com.rohit.findmy.user.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class SharingService {
    private final SharingSessionRepository sessions;
    private final UserService userService;
    private final FriendService friendService;

    public SharingService(SharingSessionRepository sessions, UserService userService, FriendService friendService) {
        this.sessions = sessions;
        this.userService = userService;
        this.friendService = friendService;
    }

    @Transactional
    public SharingResponse start(AppUser owner, UUID targetId, SharingDuration duration, boolean exact) {
        AppUser target = userService.byId(targetId);
        if (!friendService.accepted(owner.getId(), targetId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only share with accepted friends");
        }
        sessions.findActive(owner.getId(), targetId).ifPresent(s -> s.setActive(false));
        SharingSession s = new SharingSession();
        s.setOwner(owner);
        s.setTargetUser(target);
        s.setDuration(duration);
        s.setExact(exact);
        s.setExpiresAt(expiry(duration));
        sessions.save(s);
        return response(s);
    }

    @Transactional
    public void stop(AppUser owner, UUID targetId) {
        sessions.findActive(owner.getId(), targetId).ifPresent(s -> s.setActive(false));
    }

    @Transactional(readOnly = true)
    public List<SharingResponse> mine(AppUser owner) {
        return sessions.findActiveByOwner(owner.getId()).stream().map(this::response).toList();
    }

    @Transactional(readOnly = true)
    public boolean canView(AppUser viewer, AppUser owner) {
        if (viewer.getId().equals(owner.getId())) return true;
        return sessions.findActive(owner.getId(), viewer.getId()).filter(this::valid).isPresent();
    }

    @Transactional(readOnly = true)
    public boolean exactAllowed(AppUser viewer, AppUser owner) {
        if (viewer.getId().equals(owner.getId())) return true;
        return sessions.findActive(owner.getId(), viewer.getId()).filter(this::valid).map(SharingSession::isExact).orElse(false);
    }

    private boolean valid(SharingSession s) {
        return s.isActive() && (s.getExpiresAt() == null || s.getExpiresAt().isAfter(Instant.now()));
    }

    private Instant expiry(SharingDuration d) {
        return switch (d) {
            case FIFTEEN_MIN -> Instant.now().plusSeconds(15 * 60);
            case ONE_HOUR -> Instant.now().plusSeconds(60 * 60);
            case ALWAYS -> null;
        };
    }

    private SharingResponse response(SharingSession s) {
        return new SharingResponse(s.getId(), s.getOwner().getId(), s.getTargetUser().getId(),
                s.getDuration(), s.isExact(), s.isActive(), s.getExpiresAt());
    }
}

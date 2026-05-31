package com.rohit.findmy.sharing;

import com.rohit.findmy.domain.SharingDuration;
import com.rohit.findmy.user.AppUser;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "sharing_sessions")
public class SharingSession {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private AppUser owner;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private AppUser targetUser;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SharingDuration duration;

    @Column(nullable = false)
    private boolean exact = true;

    @Column(nullable = false)
    private boolean active = true;

    private Instant expiresAt;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() { createdAt = Instant.now(); }
}

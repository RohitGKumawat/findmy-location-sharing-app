package com.rohit.findmy.geofence;

import com.rohit.findmy.domain.GeofenceEventType;
import com.rohit.findmy.user.AppUser;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "geofences")
public class Geofence {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private AppUser owner;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private AppUser targetUser;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private double centerLat;

    @Column(nullable = false)
    private double centerLng;

    @Column(nullable = false)
    private double radiusMeters;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GeofenceEventType eventType;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false)
    private boolean insideLastCheck = false;

    private Instant lastTriggeredAt;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() { createdAt = Instant.now(); }
}

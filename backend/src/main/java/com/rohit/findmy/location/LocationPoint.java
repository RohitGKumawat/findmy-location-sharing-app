package com.rohit.findmy.location;

import com.rohit.findmy.user.AppUser;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "location_points", indexes = @Index(name = "idx_location_user_time", columnList = "user_id, recorded_at"))
public class LocationPoint {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private AppUser user;

    @Column(nullable = false)
    private double latitude;

    @Column(nullable = false)
    private double longitude;

    private Double speedKph;
    private Integer battery;

    @Column(nullable = false)
    private boolean approximate;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt;
}

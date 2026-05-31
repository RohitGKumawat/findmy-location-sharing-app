package com.rohit.findmy.location;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LocationPointRepository extends JpaRepository<LocationPoint, UUID> {
    Optional<LocationPoint> findTopByUserIdOrderByRecordedAtDesc(UUID userId);
    List<LocationPoint> findByUserIdAndRecordedAtBetweenOrderByRecordedAtAsc(UUID userId, Instant start, Instant end);
}

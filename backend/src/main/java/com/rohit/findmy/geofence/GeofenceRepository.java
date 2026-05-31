package com.rohit.findmy.geofence;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface GeofenceRepository extends JpaRepository<Geofence, UUID> {
    List<Geofence> findByOwnerIdOrderByCreatedAtDesc(UUID ownerId);
    List<Geofence> findByTargetUserIdAndActiveTrue(UUID targetUserId);
}

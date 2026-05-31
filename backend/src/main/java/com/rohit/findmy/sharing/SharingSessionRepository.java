package com.rohit.findmy.sharing;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SharingSessionRepository extends JpaRepository<SharingSession, UUID> {
    @Query("""
        select s from SharingSession s
        where s.owner.id = :ownerId and s.targetUser.id = :targetId and s.active = true
    """)
    Optional<SharingSession> findActive(@Param("ownerId") UUID ownerId, @Param("targetId") UUID targetId);

    @Query("""
        select s from SharingSession s
        where s.owner.id = :ownerId and s.active = true
        order by s.createdAt desc
    """)
    List<SharingSession> findActiveByOwner(@Param("ownerId") UUID ownerId);

    @Query("""
        select s from SharingSession s
        where s.targetUser.id = :viewerId
          and s.active = true
          and (s.expiresAt is null or s.expiresAt > :now)
        order by s.createdAt desc
    """)
    List<SharingSession> findVisibleToViewer(@Param("viewerId") UUID viewerId, @Param("now") Instant now);
}

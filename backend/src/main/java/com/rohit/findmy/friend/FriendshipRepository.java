package com.rohit.findmy.friend;

import com.rohit.findmy.domain.FriendshipStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FriendshipRepository extends JpaRepository<Friendship, UUID> {
    @Query("""
        select f from Friendship f
        where (f.requester.id = :userId or f.receiver.id = :userId)
        and f.status = :status
        order by f.createdAt desc
    """)
    List<Friendship> findByUserAndStatus(@Param("userId") UUID userId, @Param("status") FriendshipStatus status);

    @Query("""
        select f from Friendship f
        where f.receiver.id = :userId and f.status = 'PENDING'
        order by f.createdAt desc
    """)
    List<Friendship> findPendingReceived(@Param("userId") UUID userId);

    @Query("""
        select f from Friendship f
        where (f.requester.id = :a and f.receiver.id = :b)
           or (f.requester.id = :b and f.receiver.id = :a)
    """)
    Optional<Friendship> findBetween(@Param("a") UUID a, @Param("b") UUID b);
}

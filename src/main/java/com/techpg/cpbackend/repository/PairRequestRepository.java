package com.techpg.cpbackend.repository;

import com.techpg.cpbackend.entity.PairRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PairRequestRepository extends JpaRepository<PairRequest, UUID> {

    Optional<PairRequest> findByRequesterIdAndRequestedIdAndStatus(UUID requesterId, UUID requestedId, String status);

    List<PairRequest> findByRequestedIdAndStatus(UUID requestedId, String status);

    List<PairRequest> findByRequesterIdAndStatus(UUID requesterId, String status);

    boolean existsByRequesterIdAndRequestedIdAndStatus(UUID requesterId, UUID requestedId, String status);
}

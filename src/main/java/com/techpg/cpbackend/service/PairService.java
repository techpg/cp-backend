package com.techpg.cpbackend.service;

import com.techpg.cpbackend.entity.Pair;
import com.techpg.cpbackend.entity.PairRequest;
import com.techpg.cpbackend.entity.User;
import com.techpg.cpbackend.repository.PairRepository;
import com.techpg.cpbackend.repository.PairRequestRepository;
import com.techpg.cpbackend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PairService {

    private final PairRequestRepository pairRequestRepository;
    private final PairRepository pairRepository;
    private final UserRepository userRepository;

    /**
     * Create a pair request
     * Validates: A ≠ B, no existing active pair, no pending request
     */
    @Transactional
    public PairRequest createPairRequest(UUID requesterId, UUID requestedId) {
        // Validation 1: Cannot pair with yourself
        if (requesterId.equals(requestedId)) {
            throw new IllegalArgumentException("Cannot send pair request to yourself");
        }

        // Validation 2: Check if requested user exists
        if (!userRepository.existsById(requestedId)) {
            throw new IllegalArgumentException("Requested user does not exist");
        }

        // Validation 3: Check if either user already has an active pair
        if (pairRepository.hasActivePair(requesterId)) {
            throw new IllegalStateException("You already have an active pair");
        }
        if (pairRepository.hasActivePair(requestedId)) {
            throw new IllegalStateException("Requested user already has an active pair");
        }

        // Validation 4: Check if pending request already exists
        if (pairRequestRepository.existsByRequesterIdAndRequestedIdAndStatus(requesterId, requestedId, "PENDING")) {
            throw new IllegalStateException("Pair request already exists");
        }

        // Create and save pair request
        PairRequest pairRequest = new PairRequest();
        pairRequest.setRequesterId(requesterId);
        pairRequest.setRequestedId(requestedId);
        pairRequest.setStatus("PENDING");

        return pairRequestRepository.save(pairRequest);
    }

    /**
     * Accept a pair request
     * Creates a pair and deletes the request
     */
    @Transactional
    public Pair acceptPairRequest(UUID requestId, UUID userId) {
        PairRequest request = pairRequestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Pair request not found"));

        // Verify the user is the requested user
        if (!request.getRequestedId().equals(userId)) {
            throw new IllegalArgumentException("You are not authorized to accept this request");
        }

        // Verify request is still pending
        if (!"PENDING".equals(request.getStatus())) {
            throw new IllegalStateException("Request is no longer pending");
        }

        // Double-check no active pairs exist
        if (pairRepository.hasActivePair(request.getRequesterId()) ||
                pairRepository.hasActivePair(request.getRequestedId())) {
            throw new IllegalStateException("One or both users already have an active pair");
        }

        // Create the pair
        Pair pair = new Pair();
        pair.setUserAId(request.getRequesterId());
        pair.setUserBId(request.getRequestedId());
        pair.setIsActive(true);

        Pair savedPair = pairRepository.save(pair);

        // Delete the request
        pairRequestRepository.delete(request);

        return savedPair;
    }

    /**
     * Reject a pair request
     */
    @Transactional
    public void rejectPairRequest(UUID requestId, UUID userId) {
        PairRequest request = pairRequestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Pair request not found"));

        // Verify the user is the requested user
        if (!request.getRequestedId().equals(userId)) {
            throw new IllegalArgumentException("You are not authorized to reject this request");
        }

        // Update status to REJECTED
        request.setStatus("REJECTED");
        pairRequestRepository.save(request);
    }

    /**
     * Get active pair for a user
     */
    public Pair getActivePair(UUID userId) {
        return pairRepository.findActivePairByUserId(userId)
                .orElse(null);
    }

    /**
     * Get pair status with partner details
     */
    public PairStatusResponse getPairStatus(UUID userId) {
        Pair activePair = getActivePair(userId);

        if (activePair == null) {
            return new PairStatusResponse(false, null, null, null);
        }

        // Determine partner ID
        UUID partnerId = activePair.getUserAId().equals(userId)
                ? activePair.getUserBId()
                : activePair.getUserAId();

        // Get partner details
        User partner = userRepository.findById(partnerId)
                .orElse(null);

        return new PairStatusResponse(
                true,
                activePair.getPairId(),
                partner,
                activePair.getCreatedAt());
    }

    // Response DTO
    public record PairStatusResponse(
            boolean hasPair,
            UUID pairId,
            User partner,
            java.time.LocalDateTime pairedAt) {
    }
}

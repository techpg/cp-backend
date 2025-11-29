package com.techpg.cpbackend.controller;

import com.techpg.cpbackend.entity.Pair;
import com.techpg.cpbackend.entity.PairRequest;
import com.techpg.cpbackend.service.PairService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/pair")
@RequiredArgsConstructor
public class PairController {

    private final PairService pairService;

    /**
     * POST /pair/request - Create a pair request
     */
    @PostMapping("/request")
    public ResponseEntity<PairRequest> createPairRequest(
            Authentication authentication,
            @RequestBody Map<String, String> request) {

        UUID requesterId = UUID.fromString((String) authentication.getPrincipal());
        UUID requestedId = UUID.fromString(request.get("requestedUserId"));

        PairRequest pairRequest = pairService.createPairRequest(requesterId, requestedId);
        return ResponseEntity.ok(pairRequest);
    }

    /**
     * POST /pair/accept - Accept a pair request
     */
    @PostMapping("/accept")
    public ResponseEntity<Pair> acceptPairRequest(
            Authentication authentication,
            @RequestBody Map<String, String> request) {

        UUID userId = UUID.fromString((String) authentication.getPrincipal());
        UUID requestId = UUID.fromString(request.get("requestId"));

        Pair pair = pairService.acceptPairRequest(requestId, userId);
        return ResponseEntity.ok(pair);
    }

    /**
     * POST /pair/reject - Reject a pair request
     */
    @PostMapping("/reject")
    public ResponseEntity<Void> rejectPairRequest(
            Authentication authentication,
            @RequestBody Map<String, String> request) {

        UUID userId = UUID.fromString((String) authentication.getPrincipal());
        UUID requestId = UUID.fromString(request.get("requestId"));

        pairService.rejectPairRequest(requestId, userId);
        return ResponseEntity.ok().build();
    }

    /**
     * GET /pair/status - Get pair status for current user
     */
    @GetMapping("/status")
    public ResponseEntity<PairService.PairStatusResponse> getPairStatus(Authentication authentication) {
        UUID userId = UUID.fromString((String) authentication.getPrincipal());
        PairService.PairStatusResponse status = pairService.getPairStatus(userId);
        return ResponseEntity.ok(status);
    }
}

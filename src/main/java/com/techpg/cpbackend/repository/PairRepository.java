package com.techpg.cpbackend.repository;

import com.techpg.cpbackend.entity.Pair;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PairRepository extends JpaRepository<Pair, UUID> {

    @Query("SELECT p FROM Pair p WHERE (p.userAId = :userId OR p.userBId = :userId) AND p.isActive = true")
    Optional<Pair> findActivePairByUserId(@Param("userId") UUID userId);

    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END FROM Pair p " +
            "WHERE (p.userAId = :userId OR p.userBId = :userId) AND p.isActive = true")
    boolean hasActivePair(@Param("userId") UUID userId);
}

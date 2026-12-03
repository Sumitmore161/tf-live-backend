package com.travelathon.travel.repository;

import com.travelathon.travel.entity.RevokedToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RevokedTokenRepository
        extends JpaRepository<RevokedToken, UUID> {

    Optional<RevokedToken> findByJti(String jti);
    boolean existsByJti(String jti);
}

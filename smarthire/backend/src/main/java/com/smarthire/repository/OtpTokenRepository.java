package com.smarthire.repository;

import com.smarthire.entity.OtpToken;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface OtpTokenRepository extends JpaRepository<OtpToken, Long> {
    Optional<OtpToken> findFirstByUserIdAndChannelOrderByCreatedAtDesc(Long userId, String channel);
}

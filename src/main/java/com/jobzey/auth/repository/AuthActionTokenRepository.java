package com.jobzey.auth.repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.jobzey.auth.entity.AuthActionTokenEntity;
import com.jobzey.auth.enums.AuthActionTokenTypeEnum;

@Repository
public interface AuthActionTokenRepository extends JpaRepository<AuthActionTokenEntity, UUID> {
    Optional<AuthActionTokenEntity> findByTokenHash(String tokenHash);
    List<AuthActionTokenEntity> findAllByUser_IdAndTokenType(UUID userId, AuthActionTokenTypeEnum tokenType);
    void deleteAllByUser_IdAndTokenType(UUID userId, AuthActionTokenTypeEnum tokenType);
}


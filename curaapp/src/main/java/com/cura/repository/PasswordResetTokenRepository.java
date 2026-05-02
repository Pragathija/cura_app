package com.cura.repository;

import com.cura.model.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    Optional<PasswordResetToken> findByToken(String token);
    Optional<PasswordResetToken> findByEmailAndUsedFalse(String email);
    Optional<PasswordResetToken> findByEmailAndUserTypeAndUsedFalse(String email, String userType);
}
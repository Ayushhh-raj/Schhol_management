package com.school.service;

import com.school.entity.RefreshToken;
import com.school.entity.User;

import java.util.Optional;

public interface RefreshTokenService {
    Optional<RefreshToken> findByToken(String token);
    RefreshToken createRefreshToken(Long userId);
    RefreshToken verifyExpiration(RefreshToken token);
    void deleteByUser(User user);
    void revokeToken(String token);
}

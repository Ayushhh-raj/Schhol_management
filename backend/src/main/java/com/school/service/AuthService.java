package com.school.service;

import com.school.dto.request.LoginRequest;
import com.school.dto.request.RefreshTokenRequest;
import com.school.dto.response.LoginResponse;
import com.school.dto.response.RefreshTokenResponse;

public interface AuthService {
    LoginResponse login(LoginRequest request);
    LoginResponse verifyOtp(com.school.dto.request.OtpVerificationRequest request);
    void resendOtp(com.school.dto.request.ResendOtpRequest request);
    RefreshTokenResponse refresh(RefreshTokenRequest request);
    void logout(String refreshToken);
    void changePassword(String username, String currentPassword, String newPassword);
}

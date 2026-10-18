package com.school.service.impl;

import com.school.dto.request.LoginRequest;
import com.school.dto.request.RefreshTokenRequest;
import com.school.dto.response.LoginResponse;
import com.school.dto.response.RefreshTokenResponse;
import com.school.entity.RefreshToken;
import com.school.entity.User;
import com.school.entity.OtpVerification;
import com.school.entity.Teacher;
import com.school.entity.Student;
import com.school.entity.Parent;
import com.school.enums.UserStatus;
import com.school.exception.ResourceNotFoundException;
import com.school.exception.TokenExpiredException;
import com.school.exception.BadRequestException;
import com.school.repository.UserRepository;
import com.school.repository.OtpVerificationRepository;
import com.school.repository.TeacherRepository;
import com.school.repository.StudentRepository;
import com.school.repository.ParentRepository;
import com.school.security.CustomUserDetailsService;
import com.school.security.JwtService;
import com.school.service.AuthService;
import com.school.service.RefreshTokenService;
import com.school.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.security.SecureRandom;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final UserRepository userRepository;
    private final OtpVerificationRepository otpVerificationRepository;
    private final TeacherRepository teacherRepository;
    private final StudentRepository studentRepository;
    private final ParentRepository parentRepository;
    private final CustomUserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    @Override
    @Transactional
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + request.getUsername()));

        if (user.getStatus() == UserStatus.INACTIVE) {
            throw new DisabledException("User account is inactive.");
        }

        // Validate credentials
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        // Generate and Send OTP (Step 1 Complete)
        generateAndSendOtp(user, roles);

        return LoginResponse.builder()
                .username(user.getUsername())
                .email(user.getEmail())
                .roles(roles)
                .otpRequired(true)
                .build();
    }

    @Override
    @Transactional
    public LoginResponse verifyOtp(com.school.dto.request.OtpVerificationRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + request.getUsername()));

        OtpVerification otp = otpVerificationRepository.findTopByUserUsernameAndUsedFalseOrderByCreatedAtDesc(user.getUsername())
                .orElseThrow(() -> new BadRequestException("No active OTP found. Please request a new code."));

        // Check if expired
        if (otp.getExpiryTime().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("OTP has expired. Please request a new code.");
        }

        // Check attempts
        if (otp.getAttempts() >= 5) {
            throw new BadRequestException("Maximum OTP attempts reached. Please request a new code.");
        }

        // Verify code
        if (!otp.getOtpCode().equals(request.getOtpCode())) {
            otp.setAttempts(otp.getAttempts() + 1);
            otpVerificationRepository.save(otp);
            int remaining = 5 - otp.getAttempts();
            if (remaining <= 0) {
                throw new BadRequestException("Maximum attempts reached. This OTP is now locked.");
            }
            throw new BadRequestException("Invalid OTP code. " + remaining + " attempts remaining.");
        }

        // Success: Mark as used
        otp.setUsed(true);
        otpVerificationRepository.save(otp);

        // Generate final JWT
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());
        String accessToken = jwtService.generateToken(userDetails);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());

        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken.getToken())
                .username(user.getUsername())
                .email(user.getEmail())
                .roles(roles)
                .otpRequired(false)
                .build();
    }

    @Override
    @Transactional
    public void resendOtp(com.school.dto.request.ResendOtpRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + request.getUsername()));

        // Rate limiting: cooldown of 30 seconds
        Optional<OtpVerification> existing = otpVerificationRepository.findTopByUserUsernameAndUsedFalseOrderByCreatedAtDesc(user.getUsername());
        if (existing.isPresent()) {
            OtpVerification active = existing.get();
            LocalDateTime now = LocalDateTime.now();
            if (active.getCreatedAt().plusSeconds(30).isAfter(now)) {
                long waitTime = Duration.between(now, active.getCreatedAt().plusSeconds(30)).getSeconds();
                throw new BadRequestException("Please wait " + waitTime + " seconds before requesting another code.");
            }
        }

        // Get user roles
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());
        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        generateAndSendOtp(user, roles);
    }

    private void generateAndSendOtp(User user, List<String> roles) {
        // Secure 6-digit OTP code
        SecureRandom random = new SecureRandom();
        int otpVal = 100000 + random.nextInt(900000);
        String otpCode = String.valueOf(otpVal);

        // Expiry of 5 minutes
        LocalDateTime expiry = LocalDateTime.now().plusMinutes(5);

        // Clear active OTPs for user
        otpVerificationRepository.deleteByUserId(user.getId());

        OtpVerification otp = OtpVerification.builder()
                .user(user)
                .otpCode(otpCode)
                .expiryTime(expiry)
                .attempts(0)
                .used(false)
                .build();
        otpVerificationRepository.save(otp);

        // Send Email
        String emailTo = user.getEmail();
        String subject = "Your Portal Authentication OTP";
        String emailBody = "Dear User,\n\nYour 2-Step verification OTP code is: " + otpCode + 
                           "\nThis code expires in 5 minutes.\n\nBest regards,\nSchool Portal administration";
        emailService.sendEmail(emailTo, subject, emailBody);

        // Send SMS (Simulated in system logs and audit logs)
        String mobile = getUserMobileNumber(user, roles);
        log.info("[SMS GATEWAY LOG] Sending OTP to mobile number: {} -> SMS Content: \"[Resonance School Portal] Your 2FA OTP code is {}\"", 
                 mobile != null ? mobile : "N/A", otpCode);

        // Log OTP Audit Log
        log.info("[OTP AUDIT LOG] OTP code: {} generated for user: {} (Email: {}, Mobile: {}, Expiry: {})", 
                 otpCode, user.getUsername(), emailTo, mobile, expiry);
    }

    private String getUserMobileNumber(User user, List<String> roles) {
        if (roles.contains("ROLE_TEACHER")) {
            return teacherRepository.findByUserUsername(user.getUsername())
                    .map(Teacher::getPhoneNumber).orElse(null);
        } else if (roles.contains("ROLE_STUDENT")) {
            return studentRepository.findByUserUsername(user.getUsername())
                    .map(Student::getMobileNumber).orElse(null);
        } else if (roles.contains("ROLE_PARENT")) {
            return parentRepository.findByUserUsername(user.getUsername())
                    .map(Parent::getMobileNumber).orElse(null);
        }
        return user.getMobileNumber() != null ? user.getMobileNumber() : "9876543210";
    }

    @Override
    public RefreshTokenResponse refresh(RefreshTokenRequest request) {
        String requestRefreshToken = request.getRefreshToken();

        return refreshTokenService.findByToken(requestRefreshToken)
                .map(refreshTokenService::verifyExpiration)
                .map(RefreshToken::getUser)
                .map(user -> {
                    UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());
                    String accessToken = jwtService.generateToken(userDetails);
                    RefreshToken newRefreshToken = refreshTokenService.createRefreshToken(user.getId());
                    
                    return RefreshTokenResponse.builder()
                            .accessToken(accessToken)
                            .refreshToken(newRefreshToken.getToken())
                            .build();
                })
                .orElseThrow(() -> new TokenExpiredException("Refresh token is not in database. Please log in again."));
    }

    @Override
    public void logout(String refreshToken) {
        refreshTokenService.revokeToken(refreshToken);
    }

    @Override
    public void changePassword(String username, String currentPassword, String newPassword) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new BadRequestException("Current password does not match.");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
}

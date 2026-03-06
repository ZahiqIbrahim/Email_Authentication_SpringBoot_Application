package com.example.Email_authentication.service;

import com.example.Email_authentication.dto.*;
import com.example.Email_authentication.entity.User;
import com.example.Email_authentication.entity.VerificationToken;
import com.example.Email_authentication.repository.UserRepository;
import com.example.Email_authentication.repository.VerificationTokenRepository;
import com.example.Email_authentication.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private VerificationTokenRepository tokenRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private EmailService emailService;
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Transactional
    public MessageResponse signup(SignupRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEnabled(false);
        
        userRepository.save(user);
        
        String otp = generateOTP();
        VerificationToken verificationToken = new VerificationToken();
        verificationToken.setToken(otp);
        verificationToken.setUser(user);
        verificationToken.setExpiryDate(LocalDateTime.now().plusHours(24));
        verificationToken.setTokenType("SIGNUP");
        
        tokenRepository.save(verificationToken);
        
        emailService.sendVerificationEmail(user.getEmail(), otp);
        
        return new MessageResponse("User registered successfully. Please check your email for the verification OTP.");
    }
    
    private String generateOTP() {
        return String.format("%06d", (int)(Math.random() * 1000000));
    }
    
    @Transactional
    public MessageResponse verifyEmail(String email, String otp) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        VerificationToken verificationToken = tokenRepository.findByToken(otp)
                .orElseThrow(() -> new RuntimeException("Invalid OTP"));
        
        if (!verificationToken.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Invalid OTP for this email");
        }
        
        if (verificationToken.isUsed()) {
            throw new RuntimeException("OTP has already been used");
        }
        
        if (verificationToken.isExpired()) {
            throw new RuntimeException("OTP has expired");
        }
        
        if (!"SIGNUP".equals(verificationToken.getTokenType())) {
            throw new RuntimeException("Invalid OTP type");
        }
        
        user.setEnabled(true);
        userRepository.save(user);
        
        verificationToken.setUsed(true);
        tokenRepository.save(verificationToken);
        
        return new MessageResponse("Email verified successfully. You can now login.");
    }
    
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));
        
        if (!user.isEnabled()) {
            throw new RuntimeException("Please verify your email before logging in");
        }
        
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );
        
        String token = jwtUtil.generateToken(user.getEmail());
        
        return new AuthResponse(token, user.getEmail(), "Login successful");
    }
    
    @Transactional
    public MessageResponse requestPasswordReset(ResetPasswordRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        String otp = generateOTP();
        VerificationToken resetToken = new VerificationToken();
        resetToken.setToken(otp);
        resetToken.setUser(user);
        resetToken.setExpiryDate(LocalDateTime.now().plusHours(1));
        resetToken.setTokenType("PASSWORD_RESET");
        
        tokenRepository.save(resetToken);
        
        emailService.sendPasswordResetEmail(user.getEmail(), otp);
        
        return new MessageResponse("Password reset OTP sent. Please check your email.");
    }
    
    @Transactional
    public MessageResponse resetPassword(String email, NewPasswordRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        VerificationToken resetToken = tokenRepository.findByToken(request.getToken())
                .orElseThrow(() -> new RuntimeException("Invalid OTP"));
        
        if (!resetToken.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Invalid OTP for this email");
        }
        
        if (resetToken.isUsed()) {
            throw new RuntimeException("OTP has already been used");
        }
        
        if (resetToken.isExpired()) {
            throw new RuntimeException("OTP has expired");
        }
        
        if (!"PASSWORD_RESET".equals(resetToken.getTokenType())) {
            throw new RuntimeException("Invalid OTP type");
        }
        
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        
        resetToken.setUsed(true);
        tokenRepository.save(resetToken);
        
        return new MessageResponse("Password reset successfully. You can now login with your new password.");
    }
    
    @Transactional
    public MessageResponse deleteAccount() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        userRepository.delete(user);
        
        return new MessageResponse("Account deleted successfully");
    }
}

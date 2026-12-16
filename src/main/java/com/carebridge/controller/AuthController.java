package com.carebridge.controller;

import com.carebridge.dto.*;
import com.carebridge.entity.*;
import com.carebridge.repository.*;
import com.carebridge.security.JwtTokenProvider;
import com.carebridge.service.AuditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private AuditLogService auditLogService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse> registerUser(@RequestBody RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, "Email address is already registered!"));
        }

        if (userRepository.existsByMobile(request.getMobile())) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, "Mobile number is already registered!"));
        }

        User user = new User();
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setMobile(request.getMobile());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole() != null ? request.getRole() : RoleName.ROLE_PATIENT);
        user.setEmailVerified(true);
        user.setMobileVerified(true);

        userRepository.save(user);

        if (user.getRole() == RoleName.ROLE_PATIENT) {
            Patient patient = new Patient();
            patient.setUser(user);
            patientRepository.save(patient);
        }

        auditLogService.logAction(user.getEmail(), user.getRole().name(), "REGISTER", "User", user.getId().toString(), "127.0.0.1", "New user registered successfully");

        return ResponseEntity.ok(new ApiResponse(true, "Registration successful! Account is ready for verification."));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse> loginUser(@RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        String jwt = tokenProvider.generateToken(authentication);
        User user = userRepository.findByEmail(request.getEmail()).get();

        auditLogService.logAction(user.getEmail(), user.getRole().name(), "LOGIN", "User", user.getId().toString(), "127.0.0.1", "Successful user login");

        JwtResponse jwtResponse = new JwtResponse(jwt, user.getId(), user.getEmail(), user.getFullName(), user.getRole().name());
        return ResponseEntity.ok(new ApiResponse(true, "Login successful", jwtResponse));
    }
}

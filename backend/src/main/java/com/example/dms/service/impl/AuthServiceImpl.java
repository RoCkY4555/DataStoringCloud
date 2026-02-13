package com.example.dms.service.impl;

import com.example.dms.domain.User;
import com.example.dms.domain.AuditLog;
import com.example.dms.exception.BadRequestException;
import com.example.dms.repository.UserRepository;
import com.example.dms.repository.AuditLogRepository;
import com.example.dms.security.JwtTokenProvider;
import com.example.dms.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Override
    @Transactional
    public User register(String username, String email, String password) {
        if (userRepository.existsByUsername(username)) {
            throw new BadRequestException("Username is already taken!");
        }

        if (userRepository.existsByEmail(email)) {
            throw new BadRequestException("Email Address already in use!");
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRoles(Collections.singleton("ROLE_USER"));
        // Don't set createdAt/updatedAt manually - let JPA
        // @CreatedDate/@LastModifiedDate handle it

        User savedUser = userRepository.save(user);
        System.out.println("User registered: " + savedUser.getUsername() + ", ID: " + savedUser.getId());

        // Audit Log
        AuditLog log = new AuditLog();
        log.setUserId(savedUser.getId());
        log.setUsername(savedUser.getUsername());
        log.setAction(AuditLog.Action.REGISTER);
        log.setResourceType("USER");
        log.setResourceId(savedUser.getId());
        // Don't set timestamp manually - let JPA @CreatedDate handle it
        auditLogRepository.save(log);

        return savedUser;
    }

    @Override
    @Transactional
    public String login(String username, String password) {
        try {
            System.out.println("AuthService.login called for: " + username);
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password));

            SecurityContextHolder.getContext().setAuthentication(authentication);
            String token = tokenProvider.generateToken(authentication);
            System.out.println("Token generated successfully");

            // Audit Log
            try {
                User user = userRepository.findByUsername(username)
                        .orElseThrow(() -> new RuntimeException("User not found after authentication: " + username));
                AuditLog log = new AuditLog();
                log.setUserId(user.getId());
                log.setUsername(user.getUsername());
                log.setAction(AuditLog.Action.LOGIN);
                log.setResourceType("USER");
                log.setResourceId(user.getId());
                // Don't set timestamp manually - let JPA @CreatedDate handle it
                auditLogRepository.save(log);
                System.out.println("Audit log created");
            } catch (Exception e) {
                System.err.println("Failed to create audit log: " + e.getMessage());
                e.printStackTrace();
                // Don't fail login if audit log fails
            }

            return token;
        } catch (Exception e) {
            System.err.println("Login failed for user: " + username);
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @Override
    public long countUsers() {
        return userRepository.count();
    }
}

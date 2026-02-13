package com.example.dms.service;

import com.example.dms.domain.User;

public interface AuthService {
    User register(String username, String email, String password);

    String login(String username, String password);

    long countUsers();
}

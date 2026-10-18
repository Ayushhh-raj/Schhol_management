package com.school.controller;

import com.school.entity.User;
import com.school.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/debug")
public class DebugController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DebugController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/users")
    public List<String> getUsers() {
        return userRepository.findAll().stream()
                .map(user -> "ID: " + user.getId() + 
                             ", Username: " + user.getUsername() + 
                             ", Email: " + user.getEmail() + 
                             ", PasswordHash: " + user.getPassword() + 
                             ", MatchesPassword: " + passwordEncoder.matches("password", user.getPassword()) +
                             ", MatchesEmpty: " + passwordEncoder.matches("", user.getPassword()) +
                             ", Status: " + user.getStatus())
                .collect(Collectors.toList());
    }
}

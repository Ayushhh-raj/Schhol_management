package com.school.config;

import com.school.entity.Role;
import com.school.entity.User;
import com.school.enums.RoleType;
import com.school.enums.UserStatus;
import com.school.repository.RoleRepository;
import com.school.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashSet;

@Component
@Slf4j
public class DatabaseSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DatabaseSeeder(RoleRepository roleRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        log.info("Checking roles and admin account initialization...");
        
        // 1. Seed Roles
        for (RoleType roleType : RoleType.values()) {
            if (roleRepository.findByName(roleType).isEmpty()) {
                Role role = Role.builder().name(roleType).build();
                roleRepository.save(role);
                log.info("Seeded role: {}", roleType.name());
            }
        }

        // 2. Seed Default Admin User
        Role adminRole = roleRepository.findByName(RoleType.ROLE_ADMIN)
                .orElseThrow(() -> new IllegalStateException("ROLE_ADMIN role not seeded."));

        java.util.Optional<User> existingUser = userRepository.findByUsername("rajayushhh@gmail.com");
        if (existingUser.isPresent()) {
            User user = existingUser.get();
            user.setPassword(passwordEncoder.encode("Mummy@25483"));
            user.setMobileNumber("8298146212");
            user.setEmail("rajayushhh@gmail.com");
            user.setStatus(UserStatus.ACTIVE);
            user.getRoles().add(adminRole);
            userRepository.save(user);
            log.info("Updated user rajayushhh@gmail.com to be admin with new credentials");
        } else {
            User admin = User.builder()
                    .username("rajayushhh@gmail.com")
                    .email("rajayushhh@gmail.com")
                    .password(passwordEncoder.encode("Mummy@25483"))
                    .mobileNumber("8298146212")
                    .status(UserStatus.ACTIVE)
                    .roles(new java.util.HashSet<>(java.util.Collections.singletonList(adminRole)))
                    .build();
            userRepository.save(admin);
            log.info("Seeded admin account. Username: rajayushhh@gmail.com, Password: Mummy@25483, Mobile: 8298146212");
        }
        // 3. Self-healing cleartext/invalid user passwords
        userRepository.findAll().forEach(user -> {
            String pwd = user.getPassword();
            if (pwd == null || !pwd.startsWith("$2a$") || pwd.length() != 60) {
                log.info("Self-healing cleartext/invalid password for user: {}", user.getUsername());
                String plainPassword = (pwd == null || pwd.isBlank()) ? "password" : pwd;
                user.setPassword(passwordEncoder.encode(plainPassword));
                userRepository.save(user);
            }
        });
    }
}

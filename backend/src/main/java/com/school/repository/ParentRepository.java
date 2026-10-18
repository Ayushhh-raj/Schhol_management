package com.school.repository;

import com.school.entity.Parent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ParentRepository extends JpaRepository<Parent, Long> {
    Optional<Parent> findByUserUsername(String username);
    Optional<Parent> findByUserEmail(String email);
    Optional<Parent> findByEmail(String email);
    Optional<Parent> findByUserId(Long userId);
    boolean existsByEmail(String email);
    Page<Parent> findByFatherNameContainingIgnoreCaseOrMotherNameContainingIgnoreCaseOrGuardianNameContainingIgnoreCase(String father, String mother, String guardian, Pageable pageable);
}

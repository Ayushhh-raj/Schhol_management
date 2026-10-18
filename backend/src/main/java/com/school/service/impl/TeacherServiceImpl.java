package com.school.service.impl;

import com.school.entity.Role;
import com.school.entity.Teacher;
import com.school.entity.User;
import com.school.enums.Gender;
import com.school.enums.RoleType;
import com.school.enums.UserStatus;
import com.school.dto.request.TeacherRequest;
import com.school.dto.response.PageResponse;
import com.school.dto.response.TeacherResponse;
import com.school.exception.DuplicateResourceException;
import com.school.exception.ResourceNotFoundException;
import com.school.repository.RoleRepository;
import com.school.repository.TeacherRepository;
import com.school.repository.UserRepository;
import com.school.service.FileStorageService;
import com.school.service.TeacherService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TeacherServiceImpl implements TeacherService {

    private final TeacherRepository teacherRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final FileStorageService fileStorageService;
    private final PasswordEncoder passwordEncoder;
    private final com.school.service.EmailService emailService;

    @Override
    @Transactional
    public TeacherResponse createTeacher(TeacherRequest request) {
        if (teacherRepository.existsByEmployeeId(request.getEmployeeId())) {
            throw new DuplicateResourceException("Employee ID already exists: " + request.getEmployeeId());
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email is already registered: " + request.getEmail());
        }

        Role teacherRole = roleRepository.findByName(RoleType.ROLE_TEACHER)
                .orElseThrow(() -> new IllegalStateException("ROLE_TEACHER role not found."));

        String username = request.getUsername() != null && !request.getUsername().isBlank()
                ? request.getUsername().trim().toLowerCase()
                : request.getEmployeeId().toLowerCase();

        if (userRepository.existsByUsername(username)) {
            throw new DuplicateResourceException("Username is already taken: " + username);
        }

        String password = request.getPassword() != null && !request.getPassword().isBlank()
                ? request.getPassword()
                : "password";

        // Create User account first
        User user = User.builder()
                .username(username)
                .email(request.getEmail())
                .password(passwordEncoder.encode(password)) // custom or default password
                .status(UserStatus.ACTIVE)
                .roles(new HashSet<>(Collections.singletonList(teacherRole)))
                .build();

        User savedUser = userRepository.save(user);

        // Create Teacher profile
        Teacher teacher = Teacher.builder()
                .user(savedUser)
                .employeeId(request.getEmployeeId())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .phoneNumber(request.getPhoneNumber())
                .gender(request.getGender())
                .dob(request.getDob())
                .joiningDate(request.getJoiningDate())
                .qualification(request.getQualification())
                .specialization(request.getSpecialization())
                .address(request.getAddress())
                .status(UserStatus.ACTIVE)
                .build();

        Teacher savedTeacher = teacherRepository.save(teacher);
        emailService.sendAccountCredentialsEmail(savedUser.getEmail(), request.getFirstName(), savedUser.getUsername(), "password");
        return mapToResponse(savedTeacher);
    }

    @Override
    @Transactional
    public TeacherResponse updateTeacher(Long id, TeacherRequest request) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found with id: " + id));

        // Uniqueness checks
        if (!teacher.getEmployeeId().equalsIgnoreCase(request.getEmployeeId()) &&
                teacherRepository.existsByEmployeeId(request.getEmployeeId())) {
            throw new DuplicateResourceException("Employee ID already exists: " + request.getEmployeeId());
        }
        if (!teacher.getUser().getEmail().equalsIgnoreCase(request.getEmail()) &&
                userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email is already registered: " + request.getEmail());
        }

        // Update User details
        User user = teacher.getUser();
        user.setEmail(request.getEmail());
        
        if (request.getUsername() != null && !request.getUsername().isBlank()) {
            String newUsername = request.getUsername().trim().toLowerCase();
            if (!user.getUsername().equalsIgnoreCase(newUsername) && userRepository.existsByUsername(newUsername)) {
                throw new DuplicateResourceException("Username is already taken: " + newUsername);
            }
            user.setUsername(newUsername);
        } else {
            user.setUsername(request.getEmployeeId().toLowerCase());
        }

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        
        userRepository.save(user);

        // Update Teacher details
        teacher.setEmployeeId(request.getEmployeeId());
        teacher.setFirstName(request.getFirstName());
        teacher.setLastName(request.getLastName());
        teacher.setPhoneNumber(request.getPhoneNumber());
        teacher.setGender(request.getGender());
        teacher.setDob(request.getDob());
        teacher.setJoiningDate(request.getJoiningDate());
        teacher.setQualification(request.getQualification());
        teacher.setSpecialization(request.getSpecialization());
        teacher.setAddress(request.getAddress());

        Teacher updatedTeacher = teacherRepository.save(teacher);
        return mapToResponse(updatedTeacher);
    }

    @Override
    @Transactional
    public void deleteTeacher(Long id) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found with id: " + id));

        if (teacher.getPhotoUrl() != null) {
            fileStorageService.deleteFile(teacher.getPhotoUrl());
        }

        User user = teacher.getUser();
        
        // Delete the profile first and flush it
        teacherRepository.delete(teacher);
        teacherRepository.flush();

        // Delete the user and flush
        if (user != null) {
            userRepository.delete(user);
            userRepository.flush();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public TeacherResponse getTeacherById(Long id) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found with id: " + id));
        return mapToResponse(teacher);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<TeacherResponse> getAllTeachers(int page, int size, String sortBy, String sortDir, String status, String search) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? 
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Teacher> teacherPage;

        // Dynamic checks
        // Currently we provide simple search filter in repository
        if (search != null && !search.trim().isEmpty()) {
            teacherPage = teacherRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmployeeIdContainingIgnoreCase(search, search, search, pageable);
        } else {
            teacherPage = teacherRepository.findAll(pageable);
        }

        List<TeacherResponse> responses = teacherPage.getContent().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return PageResponse.from(teacherPage, responses);
    }

    @Override
    @Transactional
    public TeacherResponse uploadPhoto(Long id, MultipartFile file) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found with id: " + id));

        fileStorageService.validateImage(file);
        
        if (teacher.getPhotoUrl() != null) {
            fileStorageService.deleteFile(teacher.getPhotoUrl());
        }

        String fileName = fileStorageService.storeFile(file);
        teacher.setPhotoUrl(fileName);
        
        Teacher saved = teacherRepository.save(teacher);
        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public TeacherResponse updateStatus(Long id, String status) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found with id: " + id));

        UserStatus userStatus = UserStatus.valueOf(status.toUpperCase());
        teacher.setStatus(userStatus);
        
        User user = teacher.getUser();
        user.setStatus(userStatus);
        userRepository.save(user);

        Teacher saved = teacherRepository.save(teacher);
        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public TeacherResponse getTeacherByUserId(Long userId) {
        Teacher teacher = teacherRepository.findByUserUsername(
                userRepository.findById(userId)
                        .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId))
                        .getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Teacher profile not found for user: " + userId));
        return mapToResponse(teacher);
    }

    private TeacherResponse mapToResponse(Teacher teacher) {
        return TeacherResponse.builder()
                .id(teacher.getId())
                .userId(teacher.getUser().getId())
                .username(teacher.getUser().getUsername())
                .employeeId(teacher.getEmployeeId())
                .firstName(teacher.getFirstName())
                .lastName(teacher.getLastName())
                .email(teacher.getUser().getEmail())
                .phoneNumber(teacher.getPhoneNumber())
                .gender(teacher.getGender())
                .dob(teacher.getDob())
                .joiningDate(teacher.getJoiningDate())
                .qualification(teacher.getQualification())
                .specialization(teacher.getSpecialization())
                .address(teacher.getAddress())
                .photoUrl(teacher.getPhotoUrl())
                .status(teacher.getStatus())
                .build();
    }
}

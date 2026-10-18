package com.school.service.impl;

import com.school.entity.Parent;
import com.school.entity.Role;
import com.school.entity.Student;
import com.school.entity.User;
import com.school.enums.RoleType;
import com.school.enums.UserStatus;
import com.school.dto.request.ParentRequest;
import com.school.dto.response.PageResponse;
import com.school.dto.response.ParentResponse;
import com.school.dto.response.StudentResponse;
import com.school.exception.DuplicateResourceException;
import com.school.exception.ForbiddenException;
import com.school.exception.ResourceNotFoundException;
import com.school.repository.ParentRepository;
import com.school.repository.RoleRepository;
import com.school.repository.StudentRepository;
import com.school.repository.UserRepository;
import com.school.service.ParentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ParentServiceImpl implements ParentService {

    private final ParentRepository parentRepository;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final com.school.service.EmailService emailService;

    @Override
    @Transactional
    public ParentResponse createParent(ParentRequest request) {
        if (parentRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Parent email already exists: " + request.getEmail());
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already registered: " + request.getEmail());
        }

        Role parentRole = roleRepository.findByName(RoleType.ROLE_PARENT)
                .orElseThrow(() -> new IllegalStateException("ROLE_PARENT role not found."));

        String username = request.getUsername() != null && !request.getUsername().isBlank()
                ? request.getUsername().trim().toLowerCase()
                : request.getEmail().substring(0, request.getEmail().indexOf('@'));

        if (userRepository.existsByUsername(username)) {
            if (request.getUsername() != null && !request.getUsername().isBlank()) {
                throw new DuplicateResourceException("Username is already taken: " + username);
            }
            username = username + "_" + System.currentTimeMillis() % 1000;
        }

        String password = request.getPassword() != null && !request.getPassword().isBlank()
                ? request.getPassword()
                : "password";

        User user = User.builder()
                .username(username.toLowerCase())
                .email(request.getEmail())
                .password(passwordEncoder.encode(password)) // custom or default password
                .status(UserStatus.ACTIVE)
                .roles(new HashSet<>(Collections.singletonList(parentRole)))
                .build();

        User savedUser = userRepository.save(user);

        Parent parent = Parent.builder()
                .user(savedUser)
                .fatherName(request.getFatherName())
                .motherName(request.getMotherName())
                .guardianName(request.getGuardianName())
                .email(request.getEmail())
                .mobileNumber(request.getMobileNumber())
                .address(request.getAddress())
                .occupation(request.getOccupation())
                .build();

        Parent savedParent = parentRepository.save(parent);
        emailService.sendAccountCredentialsEmail(savedUser.getEmail(), request.getFatherName(), savedUser.getUsername(), "password");
        return mapToResponse(savedParent);
    }

    @Override
    @Transactional
    public ParentResponse updateParent(Long id, ParentRequest request) {
        Parent parent = parentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Parent not found with id: " + id));

        if (!parent.getEmail().equalsIgnoreCase(request.getEmail()) &&
                parentRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Parent email already exists: " + request.getEmail());
        }

        User user = parent.getUser();
        user.setEmail(request.getEmail());
        
        if (request.getUsername() != null && !request.getUsername().isBlank()) {
            String newUsername = request.getUsername().trim().toLowerCase();
            if (!user.getUsername().equalsIgnoreCase(newUsername) && userRepository.existsByUsername(newUsername)) {
                throw new DuplicateResourceException("Username is already taken: " + newUsername);
            }
            user.setUsername(newUsername);
        }

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        
        userRepository.save(user);

        parent.setFatherName(request.getFatherName());
        parent.setMotherName(request.getMotherName());
        parent.setGuardianName(request.getGuardianName());
        parent.setEmail(request.getEmail());
        parent.setMobileNumber(request.getMobileNumber());
        parent.setAddress(request.getAddress());
        parent.setOccupation(request.getOccupation());

        Parent updated = parentRepository.save(parent);
        return mapToResponse(updated);
    }

    @Override
    @Transactional
    public void deleteParent(Long id) {
        Parent parent = parentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Parent not found with id: " + id));

        List<Student> students = studentRepository.findByParentId(id);
        for (Student student : students) {
            student.setParent(null);
            studentRepository.save(student);
        }
        studentRepository.flush(); // Flush unlinked students first

        User user = parent.getUser();

        // Delete Parent profile and flush
        parentRepository.delete(parent);
        parentRepository.flush();

        // Delete associated user and flush
        if (user != null) {
            userRepository.delete(user);
            userRepository.flush();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ParentResponse getParentById(Long id) {
        Parent parent = parentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Parent not found with id: " + id));
        return mapToResponse(parent);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ParentResponse> getAllParents(int page, int size, String sortBy, String sortDir, String search) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? 
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Parent> parentPage;

        if (search != null && !search.trim().isEmpty()) {
            parentPage = parentRepository.findByFatherNameContainingIgnoreCaseOrMotherNameContainingIgnoreCaseOrGuardianNameContainingIgnoreCase(search, search, search, pageable);
        } else {
            parentPage = parentRepository.findAll(pageable);
        }

        List<ParentResponse> responses = parentPage.getContent().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return PageResponse.from(parentPage, responses);
    }

    @Override
    @Transactional
    public ParentResponse linkStudentToParent(Long parentId, Long studentId) {
        Parent parent = parentRepository.findById(parentId)
                .orElseThrow(() -> new ResourceNotFoundException("Parent not found with id: " + parentId));

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));

        student.setParent(parent);
        studentRepository.save(student);

        return mapToResponse(parent);
    }

    @Override
    @Transactional
    public ParentResponse unlinkStudent(Long parentId, Long studentId) {
        Parent parent = parentRepository.findById(parentId)
                .orElseThrow(() -> new ResourceNotFoundException("Parent not found with id: " + parentId));

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));

        if (student.getParent() != null && student.getParent().getId().equals(parentId)) {
            student.setParent(null);
            studentRepository.save(student);
        }

        return mapToResponse(parent);
    }

    @Override
    @Transactional(readOnly = true)
    public ParentResponse getParentByUserId(Long userId) {
        Parent parent = parentRepository.findByUserUsername(
                userRepository.findById(userId)
                        .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId))
                        .getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Parent profile not found for user: " + userId));
        return mapToResponse(parent);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentResponse> getChildrenOfParent(Long parentId) {
        if (!parentRepository.existsById(parentId)) {
            throw new ResourceNotFoundException("Parent not found with id: " + parentId);
        }
        return studentRepository.findByParentId(parentId).stream()
                .map(student -> StudentResponse.builder()
                        .id(student.getId())
                        .firstName(student.getFirstName())
                        .lastName(student.getLastName())
                        .admissionNumber(student.getAdmissionNumber())
                        .rollNumber(student.getRollNumber())
                        .className(student.getSchoolClass() != null ? student.getSchoolClass().getName() : null)
                        .sectionName(student.getSection() != null ? student.getSection().getName() : null)
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public void validateParentAccessToStudent(Long parentUserId, Long studentId) {
        Parent parent = parentRepository.findByUserUsername(
                userRepository.findById(parentUserId)
                        .orElseThrow(() -> new ResourceNotFoundException("User not found"))
                        .getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Parent profile not found"));

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        if (student.getParent() == null || !student.getParent().getId().equals(parent.getId())) {
            throw new ForbiddenException("Access Denied: Student is not linked to this parent account.");
        }
    }

    private ParentResponse mapToResponse(Parent parent) {
        List<ParentResponse.ChildDto> children = studentRepository.findByParentId(parent.getId()).stream()
                .map(student -> ParentResponse.ChildDto.builder()
                        .id(student.getId())
                        .name(student.getFirstName() + " " + student.getLastName())
                        .admissionNumber(student.getAdmissionNumber())
                        .className(student.getSchoolClass() != null ? student.getSchoolClass().getName() : null)
                        .build())
                .collect(Collectors.toList());

        return ParentResponse.builder()
                .id(parent.getId())
                .userId(parent.getUser().getId())
                .username(parent.getUser().getUsername())
                .fatherName(parent.getFatherName())
                .motherName(parent.getMotherName())
                .guardianName(parent.getGuardianName())
                .email(parent.getEmail())
                .mobileNumber(parent.getMobileNumber())
                .address(parent.getAddress())
                .occupation(parent.getOccupation())
                .children(children)
                .build();
    }
}

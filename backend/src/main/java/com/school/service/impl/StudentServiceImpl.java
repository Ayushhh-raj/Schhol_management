package com.school.service.impl;

import com.school.entity.*;
import com.school.enums.Gender;
import com.school.enums.RoleType;
import com.school.enums.UserStatus;
import com.school.dto.request.StudentRequest;
import com.school.dto.response.PageResponse;
import com.school.dto.response.StudentResponse;
import com.school.exception.BadRequestException;
import com.school.exception.DuplicateResourceException;
import com.school.exception.ResourceNotFoundException;
import com.school.repository.*;
import com.school.service.FileStorageService;
import com.school.service.StudentService;
import com.school.specification.StudentSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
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
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final SectionRepository sectionRepository;
    private final ParentRepository parentRepository;
    private final FileStorageService fileStorageService;
    private final PasswordEncoder passwordEncoder;
    private final com.school.service.EmailService emailService;

    @Override
    @Transactional
    public StudentResponse createStudent(StudentRequest request) {
        if (studentRepository.existsByAdmissionNumber(request.getAdmissionNumber())) {
            throw new DuplicateResourceException("Admission number already exists: " + request.getAdmissionNumber());
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email is already registered: " + request.getEmail());
        }

        SchoolClass schoolClass = null;
        if (request.getClassId() != null) {
            schoolClass = schoolClassRepository.findById(request.getClassId())
                    .orElseThrow(() -> new ResourceNotFoundException("Class not found with id: " + request.getClassId()));
        }

        Section section = null;
        if (request.getSectionId() != null) {
            section = sectionRepository.findById(request.getSectionId())
                    .orElseThrow(() -> new ResourceNotFoundException("Section not found with id: " + request.getSectionId()));
            
            // Verify section belongs to class
            if (schoolClass != null && !section.getSchoolClass().getId().equals(schoolClass.getId())) {
                throw new BadRequestException("The section must belong to the assigned class.");
            }
        }

        // Verify roll number constraints
        if (schoolClass != null && section != null &&
                studentRepository.existsBySchoolClassIdAndSectionIdAndRollNumber(schoolClass.getId(), section.getId(), request.getRollNumber())) {
            throw new DuplicateResourceException("Roll number " + request.getRollNumber() + " already exists in class " + schoolClass.getName() + " section " + section.getName());
        }

        Parent parent = null;
        if (request.getParentId() != null) {
            parent = parentRepository.findById(request.getParentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent not found with id: " + request.getParentId()));
        }

        // Create User account first
        Role studentRole = roleRepository.findByName(RoleType.ROLE_STUDENT)
                .orElseThrow(() -> new IllegalStateException("ROLE_STUDENT role not found."));

        String username = request.getUsername() != null && !request.getUsername().isBlank()
                ? request.getUsername().trim().toLowerCase()
                : request.getAdmissionNumber().toLowerCase();

        if (userRepository.existsByUsername(username)) {
            throw new DuplicateResourceException("Username is already taken: " + username);
        }

        String password = request.getPassword() != null && !request.getPassword().isBlank()
                ? request.getPassword()
                : "password";

        User user = User.builder()
                .username(username)
                .email(request.getEmail())
                .password(passwordEncoder.encode(password)) // custom or default password
                .status(UserStatus.ACTIVE)
                .roles(new HashSet<>(Collections.singletonList(studentRole)))
                .build();

        User savedUser = userRepository.save(user);

        // Create Student profile
        Student student = Student.builder()
                .user(savedUser)
                .parent(parent)
                .schoolClass(schoolClass)
                .section(section)
                .admissionNumber(request.getAdmissionNumber())
                .rollNumber(request.getRollNumber())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .dob(request.getDob())
                .gender(request.getGender())
                .email(request.getEmail())
                .mobileNumber(request.getMobileNumber())
                .address(request.getAddress())
                .admissionDate(request.getAdmissionDate())
                .status(UserStatus.ACTIVE)
                .build();

        Student savedStudent = studentRepository.save(student);
        emailService.sendAccountCredentialsEmail(savedUser.getEmail(), request.getFirstName(), savedUser.getUsername(), "password");
        return mapToResponse(savedStudent);
    }

    @Override
    @Transactional
    public StudentResponse updateStudent(Long id, StudentRequest request) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));

        // Uniqueness checks
        if (!student.getAdmissionNumber().equalsIgnoreCase(request.getAdmissionNumber()) &&
                studentRepository.existsByAdmissionNumber(request.getAdmissionNumber())) {
            throw new DuplicateResourceException("Admission number already exists: " + request.getAdmissionNumber());
        }
        if (!student.getEmail().equalsIgnoreCase(request.getEmail()) &&
                userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email is already registered: " + request.getEmail());
        }

        SchoolClass schoolClass = null;
        if (request.getClassId() != null) {
            schoolClass = schoolClassRepository.findById(request.getClassId())
                    .orElseThrow(() -> new ResourceNotFoundException("Class not found with id: " + request.getClassId()));
        }

        Section section = null;
        if (request.getSectionId() != null) {
            section = sectionRepository.findById(request.getSectionId())
                    .orElseThrow(() -> new ResourceNotFoundException("Section not found with id: " + request.getSectionId()));
            
            if (schoolClass != null && !section.getSchoolClass().getId().equals(schoolClass.getId())) {
                throw new BadRequestException("The section must belong to the assigned class.");
            }
        }

        // Verify roll number constraints if changed
        if (schoolClass != null && section != null &&
                studentRepository.existsBySchoolClassIdAndSectionIdAndRollNumberAndIdNot(
                        schoolClass.getId(), section.getId(), request.getRollNumber(), id)) {
            throw new DuplicateResourceException("Roll number " + request.getRollNumber() + " already exists in class " + schoolClass.getName() + " section " + section.getName());
        }

        Parent parent = null;
        if (request.getParentId() != null) {
            parent = parentRepository.findById(request.getParentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent not found with id: " + request.getParentId()));
        }

        // Update User details
        User user = student.getUser();
        user.setEmail(request.getEmail());
        
        if (request.getUsername() != null && !request.getUsername().isBlank()) {
            String newUsername = request.getUsername().trim().toLowerCase();
            if (!user.getUsername().equalsIgnoreCase(newUsername) && userRepository.existsByUsername(newUsername)) {
                throw new DuplicateResourceException("Username is already taken: " + newUsername);
            }
            user.setUsername(newUsername);
        } else {
            user.setUsername(request.getAdmissionNumber().toLowerCase());
        }

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        
        userRepository.save(user);

        // Update Student details
        student.setAdmissionNumber(request.getAdmissionNumber());
        student.setRollNumber(request.getRollNumber());
        student.setFirstName(request.getFirstName());
        student.setLastName(request.getLastName());
        student.setDob(request.getDob());
        student.setGender(request.getGender());
        student.setEmail(request.getEmail());
        student.setMobileNumber(request.getMobileNumber());
        student.setAddress(request.getAddress());
        student.setAdmissionDate(request.getAdmissionDate());
        student.setSchoolClass(schoolClass);
        student.setSection(section);
        student.setParent(parent);

        Student updatedStudent = studentRepository.save(student);
        return mapToResponse(updatedStudent);
    }

    @Override
    @Transactional
    public void deleteStudent(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));

        // Delete photo if exists
        if (student.getPhotoUrl() != null) {
            fileStorageService.deleteFile(student.getPhotoUrl());
        }

        User user = student.getUser();

        // Delete Student profile and flush
        studentRepository.delete(student);
        studentRepository.flush();

        // Delete associated user and flush
        if (user != null) {
            userRepository.delete(user);
            userRepository.flush();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse getStudentById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
        return mapToResponse(student);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<StudentResponse> getAllStudents(
            int page, int size, String sortBy, String sortDir, 
            Long classId, Long sectionId, String gender, String status, String search) {
        
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? 
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        
        Pageable pageable = PageRequest.of(page, size, sort);

        Gender genderEnum = (gender != null && !gender.trim().isEmpty()) ? Gender.valueOf(gender.toUpperCase()) : null;
        UserStatus statusEnum = (status != null && !status.trim().isEmpty()) ? UserStatus.valueOf(status.toUpperCase()) : null;

        Specification<Student> spec = Specification.where(StudentSpecification.hasClass(classId))
                .and(StudentSpecification.hasSection(sectionId))
                .and(StudentSpecification.hasGender(genderEnum))
                .and(StudentSpecification.hasStatus(statusEnum))
                .and(StudentSpecification.searchBy(search));

        Page<Student> studentPage = studentRepository.findAll(spec, pageable);

        List<StudentResponse> responses = studentPage.getContent().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return PageResponse.from(studentPage, responses);
    }

    @Override
    @Transactional
    public StudentResponse uploadPhoto(Long id, MultipartFile file) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));

        fileStorageService.validateImage(file);
        
        // Delete old photo if it exists
        if (student.getPhotoUrl() != null) {
            fileStorageService.deleteFile(student.getPhotoUrl());
        }

        String fileName = fileStorageService.storeFile(file);
        student.setPhotoUrl(fileName);
        
        Student saved = studentRepository.save(student);
        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public StudentResponse updateStatus(Long id, String status) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));

        UserStatus userStatus = UserStatus.valueOf(status.toUpperCase());
        student.setStatus(userStatus);
        
        User user = student.getUser();
        user.setStatus(userStatus);
        userRepository.save(user);

        Student saved = studentRepository.save(student);
        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse getStudentByUserId(Long userId) {
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for user: " + userId));
        return mapToResponse(student);
    }

    private StudentResponse mapToResponse(Student student) {
        String className = student.getSchoolClass() != null ? student.getSchoolClass().getName() : null;
        String sectionName = student.getSection() != null ? student.getSection().getName() : null;
        String parentName = student.getParent() != null ? 
                student.getParent().getFatherName() + " / " + student.getParent().getMotherName() : null;

        return StudentResponse.builder()
                .id(student.getId())
                .userId(student.getUser().getId())
                .username(student.getUser().getUsername())
                .admissionNumber(student.getAdmissionNumber())
                .rollNumber(student.getRollNumber())
                .firstName(student.getFirstName())
                .lastName(student.getLastName())
                .dob(student.getDob())
                .gender(student.getGender())
                .email(student.getEmail())
                .mobileNumber(student.getMobileNumber())
                .address(student.getAddress())
                .admissionDate(student.getAdmissionDate())
                .photoUrl(student.getPhotoUrl())
                .status(student.getStatus())
                .classId(student.getSchoolClass() != null ? student.getSchoolClass().getId() : null)
                .className(className)
                .sectionId(student.getSection() != null ? student.getSection().getId() : null)
                .sectionName(sectionName)
                .parentId(student.getParent() != null ? student.getParent().getId() : null)
                .parentName(parentName)
                .build();
    }
}

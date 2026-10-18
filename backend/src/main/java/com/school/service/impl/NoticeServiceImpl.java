package com.school.service.impl;

import com.school.entity.*;
import com.school.enums.NoticeAudience;
import com.school.enums.RoleType;
import com.school.dto.request.NoticeRequest;
import com.school.dto.response.NoticeResponse;
import com.school.dto.response.PageResponse;
import com.school.exception.BadRequestException;
import com.school.exception.ResourceNotFoundException;
import com.school.repository.*;
import com.school.service.NoticeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NoticeServiceImpl implements NoticeService {

    private final NoticeRepository noticeRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final ParentRepository parentRepository;

    @Override
    @Transactional
    public NoticeResponse createNotice(NoticeRequest request, String currentUsername) {
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("User session invalid"));

        if (request.getExpiryDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("Expiry date cannot be in the past.");
        }

        SchoolClass schoolClass = null;
        if (request.getTargetAudience() == NoticeAudience.CLASS_SPECIFIC) {
            if (request.getClassId() == null) {
                throw new BadRequestException("Class ID is required for class-specific notices.");
            }
            schoolClass = schoolClassRepository.findById(request.getClassId())
                    .orElseThrow(() -> new ResourceNotFoundException("Class not found"));
        }

        Notice notice = Notice.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .noticeDate(LocalDate.now())
                .expiryDate(request.getExpiryDate())
                .priority(request.getPriority())
                .targetAudience(request.getTargetAudience())
                .schoolClass(schoolClass)
                .createdBy(currentUser)
                .build();

        Notice saved = noticeRepository.save(notice);
        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public NoticeResponse updateNotice(Long id, NoticeRequest request) {
        Notice notice = noticeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notice not found"));

        if (request.getExpiryDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("Expiry date cannot be in the past.");
        }

        SchoolClass schoolClass = null;
        if (request.getTargetAudience() == NoticeAudience.CLASS_SPECIFIC) {
            if (request.getClassId() == null) {
                throw new BadRequestException("Class ID is required for class-specific notices.");
            }
            schoolClass = schoolClassRepository.findById(request.getClassId())
                    .orElseThrow(() -> new ResourceNotFoundException("Class not found"));
        }

        notice.setTitle(request.getTitle());
        notice.setDescription(request.getDescription());
        notice.setExpiryDate(request.getExpiryDate());
        notice.setPriority(request.getPriority());
        notice.setTargetAudience(request.getTargetAudience());
        notice.setSchoolClass(schoolClass);

        Notice updated = noticeRepository.save(notice);
        return mapToResponse(updated);
    }

    @Override
    @Transactional
    public void deleteNotice(Long id) {
        if (!noticeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Notice not found");
        }
        noticeRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public NoticeResponse getNoticeById(Long id) {
        Notice notice = noticeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notice not found"));
        return mapToResponse(notice);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<NoticeResponse> getAllNotices(int page, int size, String sortBy, String sortDir, String search) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? 
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Notice> noticePage;

        if (search != null && !search.trim().isEmpty()) {
            noticePage = noticeRepository.findByTitleContainingIgnoreCase(search, pageable);
        } else {
            noticePage = noticeRepository.findAll(pageable);
        }

        List<NoticeResponse> responses = noticePage.getContent().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return PageResponse.from(noticePage, responses);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NoticeResponse> getActiveNoticesForUser(String currentUsername) {
        User user = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("User session invalid"));

        LocalDate today = LocalDate.now();
        List<Notice> notices = new ArrayList<>();

        boolean isAdmin = user.getRoles().stream().anyMatch(r -> r.getName() == RoleType.ROLE_ADMIN);
        boolean isTeacher = user.getRoles().stream().anyMatch(r -> r.getName() == RoleType.ROLE_TEACHER);
        boolean isStudent = user.getRoles().stream().anyMatch(r -> r.getName() == RoleType.ROLE_STUDENT);
        boolean isParent = user.getRoles().stream().anyMatch(r -> r.getName() == RoleType.ROLE_PARENT);

        if (isAdmin) {
            // Admin sees all active notices
            notices = noticeRepository.findAll().stream()
                    .filter(n -> n.getExpiryDate().isAfter(today) || n.getExpiryDate().isEqual(today))
                    .collect(Collectors.toList());
        } else if (isTeacher) {
            notices = noticeRepository.findActiveNoticesForUser(today, NoticeAudience.TEACHERS, null);
        } else if (isStudent) {
            Student student = studentRepository.findByUserId(user.getId()).orElse(null);
            Long classId = (student != null && student.getSchoolClass() != null) ? student.getSchoolClass().getId() : null;
            notices = noticeRepository.findActiveNoticesForUser(today, NoticeAudience.STUDENTS, classId);
        } else if (isParent) {
            Parent parent = parentRepository.findByUserId(user.getId()).orElse(null);
            if (parent != null) {
                // Fetch notices for Parents
                notices = new ArrayList<>(noticeRepository.findActiveNoticesForUser(today, NoticeAudience.PARENTS, null));
                
                // Add class-specific notices for their children
                List<Student> children = studentRepository.findByParentId(parent.getId());
                for (Student child : children) {
                    if (child.getSchoolClass() != null) {
                        List<Notice> childNotices = noticeRepository.findActiveNoticesForUser(today, NoticeAudience.STUDENTS, child.getSchoolClass().getId());
                        // Merge unique notices
                        for (Notice cn : childNotices) {
                            if (!notices.contains(cn)) {
                                notices.add(cn);
                            }
                        }
                    }
                }
            }
        }

        return notices.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private NoticeResponse mapToResponse(Notice n) {
        String className = n.getSchoolClass() != null ? n.getSchoolClass().getName() : "All Classes";
        String createdByName = n.getCreatedBy() != null ? n.getCreatedBy().getUsername() : null;

        return NoticeResponse.builder()
                .id(n.getId())
                .title(n.getTitle())
                .description(n.getDescription())
                .noticeDate(n.getNoticeDate())
                .expiryDate(n.getExpiryDate())
                .priority(n.getPriority())
                .targetAudience(n.getTargetAudience())
                .classId(n.getSchoolClass() != null ? n.getSchoolClass().getId() : null)
                .className(className)
                .createdById(n.getCreatedBy() != null ? n.getCreatedBy().getId() : null)
                .createdByName(createdByName)
                .build();
    }
}

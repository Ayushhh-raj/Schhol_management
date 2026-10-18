package com.school.dto.response;

import com.school.enums.Gender;
import com.school.enums.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentResponse {
    private Long id;
    private Long userId;
    private String username;
    private String admissionNumber;
    private String rollNumber;
    private String firstName;
    private String lastName;
    private LocalDate dob;
    private Gender gender;
    private String email;
    private String mobileNumber;
    private String address;
    private LocalDate admissionDate;
    private String photoUrl;
    private UserStatus status;
    private Long classId;
    private String className;
    private Long sectionId;
    private String sectionName;
    private Long parentId;
    private String parentName;
}

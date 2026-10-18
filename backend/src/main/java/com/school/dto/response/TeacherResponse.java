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
public class TeacherResponse {
    private Long id;
    private Long userId;
    private String username;
    private String employeeId;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private Gender gender;
    private LocalDate dob;
    private LocalDate joiningDate;
    private String qualification;
    private String specialization;
    private String address;
    private String photoUrl;
    private UserStatus status;
}

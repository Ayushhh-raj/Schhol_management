package com.school.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParentResponse {
    private Long id;
    private Long userId;
    private String username;
    private String fatherName;
    private String motherName;
    private String guardianName;
    private String email;
    private String mobileNumber;
    private String address;
    private String occupation;
    private List<ChildDto> children;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ChildDto {
        private Long id;
        private String name;
        private String admissionNumber;
        private String className;
    }
}

package com.school.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SectionResponse {
    private Long id;
    private String name;
    private String code;
    private Long classId;
    private String className;
    private Long sectionTeacherId;
    private String sectionTeacherName;
}

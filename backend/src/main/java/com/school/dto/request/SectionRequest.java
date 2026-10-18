package com.school.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SectionRequest {

    @NotBlank(message = "Section name is required")
    private String name;

    @NotBlank(message = "Section code is required")
    private String code;

    @NotNull(message = "Class ID is required")
    private Long classId;

    private Long sectionTeacherId;
}

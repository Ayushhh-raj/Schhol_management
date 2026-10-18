package com.school.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BulkMarksRequest {

    @NotNull(message = "Exam schedule ID is required")
    private Long examScheduleId;

    @NotEmpty(message = "Marks list cannot be empty")
    @Valid
    private List<StudentMarksItem> marksList;
}

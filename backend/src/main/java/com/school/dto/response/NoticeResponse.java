package com.school.dto.response;

import com.school.enums.NoticeAudience;
import com.school.enums.NoticePriority;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NoticeResponse {
    private Long id;
    private String title;
    private String description;
    private LocalDate noticeDate;
    private LocalDate expiryDate;
    private NoticePriority priority;
    private NoticeAudience targetAudience;
    private Long classId;
    private String className;
    private Long createdById;
    private String createdByName;
}

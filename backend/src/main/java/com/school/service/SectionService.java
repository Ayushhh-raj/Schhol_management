package com.school.service;

import com.school.dto.request.SectionRequest;
import com.school.dto.response.SectionResponse;

import java.util.List;

public interface SectionService {
    SectionResponse createSection(SectionRequest request);
    SectionResponse updateSection(Long id, SectionRequest request);
    void deleteSection(Long id);
    SectionResponse getSectionById(Long id);
    List<SectionResponse> getSectionsByClassId(Long classId);
    List<SectionResponse> getAllSections();
}

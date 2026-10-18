package com.school.service;

import com.school.dto.request.NoticeRequest;
import com.school.dto.response.NoticeResponse;
import com.school.dto.response.PageResponse;

import java.util.List;

public interface NoticeService {
    NoticeResponse createNotice(NoticeRequest request, String currentUsername);
    NoticeResponse updateNotice(Long id, NoticeRequest request);
    void deleteNotice(Long id);
    NoticeResponse getNoticeById(Long id);
    PageResponse<NoticeResponse> getAllNotices(int page, int size, String sortBy, String sortDir, String search);
    List<NoticeResponse> getActiveNoticesForUser(String currentUsername);
}

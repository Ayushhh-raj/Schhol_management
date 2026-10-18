package com.school.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {
    String storeFile(MultipartFile file);
    void deleteFile(String fileName);
    void validateImage(MultipartFile file);
    void validateDocument(MultipartFile file);
}

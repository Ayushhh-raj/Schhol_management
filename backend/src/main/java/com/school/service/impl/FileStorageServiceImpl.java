package com.school.service.impl;

import com.school.exception.BadRequestException;
import com.school.service.FileStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.UUID;

@Service
@Slf4j
public class FileStorageServiceImpl implements FileStorageService {

    private final Path fileStorageLocation;

    public FileStorageServiceImpl(@Value("${app.upload.path}") String uploadDir) {
        this.fileStorageLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (IOException ex) {
            log.error("Could not create the directory where the uploaded files will be stored.", ex);
            throw new RuntimeException("Could not create the upload directory.", ex);
        }
    }

    @Override
    public String storeFile(MultipartFile file) {
        String originalFileName = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));
        if (originalFileName.contains("..")) {
            throw new BadRequestException("Filename contains invalid path sequence: " + originalFileName);
        }

        // Generate unique name
        String fileExtension = "";
        int index = originalFileName.lastIndexOf('.');
        if (index > 0) {
            fileExtension = originalFileName.substring(index);
        }
        
        String fileName = UUID.randomUUID().toString() + fileExtension;

        try {
            Path targetLocation = this.fileStorageLocation.resolve(fileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            return fileName;
        } catch (IOException ex) {
            log.error("Failed to store file {}", originalFileName, ex);
            throw new BadRequestException("Could not store file. Please try again!");
        }
    }

    @Override
    public void deleteFile(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            return;
        }
        try {
            Path filePath = this.fileStorageLocation.resolve(fileName).normalize();
            File file = filePath.toFile();
            if (file.exists()) {
                file.delete();
                log.info("Deleted file: {}", fileName);
            }
        } catch (Exception ex) {
            log.error("Could not delete file: {}", fileName, ex);
        }
    }

    @Override
    public void validateImage(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BadRequestException("File is empty");
        }
        
        // Check size (max 2MB for images)
        if (file.getSize() > 2 * 1024 * 1024) {
            throw new BadRequestException("Image file size must be less than 2MB");
        }

        String contentType = file.getContentType();
        if (contentType == null || (!contentType.equals("image/jpeg") && !contentType.equals("image/png") && !contentType.equals("image/webp"))) {
            throw new BadRequestException("Only JPEG, PNG and WEBP image formats are supported");
        }
    }

    @Override
    public void validateDocument(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BadRequestException("File is empty");
        }

        // Check size (max 10MB for documents)
        if (file.getSize() > 10 * 1024 * 1024) {
            throw new BadRequestException("Document size must be less than 10MB");
        }

        String contentType = file.getContentType();
        if (contentType == null || (!contentType.equals("application/pdf") && 
                                    !contentType.equals("application/msword") && 
                                    !contentType.equals("application/vnd.openxmlformats-officedocument.wordprocessingml.document") &&
                                    !contentType.equals("image/jpeg") &&
                                    !contentType.equals("image/png"))) {
            throw new BadRequestException("Unsupported file type. Supported types: PDF, Word Doc, JPEG, PNG");
        }
    }
}

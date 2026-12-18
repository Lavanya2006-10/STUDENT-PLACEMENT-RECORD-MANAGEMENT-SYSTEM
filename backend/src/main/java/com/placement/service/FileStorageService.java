package com.placement.service;

import com.placement.exception.BadRequestException;
import com.placement.exception.ResourceNotFoundException;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Set<String> IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp");
    private static final Set<String> RESUME_EXTENSIONS = Set.of("pdf", "doc", "docx");
    private static final Set<String> OFFER_EXTENSIONS = Set.of("pdf");

    private final Path rootDir;

    public FileStorageService(@Value("${app.storage.upload-dir:./uploads}") String uploadDir) {
        this.rootDir = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(rootDir.resolve("photos"));
            Files.createDirectories(rootDir.resolve("resumes"));
            Files.createDirectories(rootDir.resolve("offers"));
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize upload directories", e);
        }
    }

    public String storePhoto(MultipartFile file) {
        return store(file, "photos", IMAGE_EXTENSIONS, 5 * 1024 * 1024L, "Only JPG, JPEG, PNG, or WEBP images up to 5MB are allowed.");
    }

    public String storeResume(MultipartFile file) {
        return store(file, "resumes", RESUME_EXTENSIONS, 10 * 1024 * 1024L, "Only PDF, DOC, or DOCX resumes up to 10MB are allowed.");
    }

    public String storeOfferLetter(MultipartFile file) {
        return store(file, "offers", OFFER_EXTENSIONS, 10 * 1024 * 1024L, "Only PDF offer letters up to 10MB are allowed.");
    }

    public String saveOfferLetterBytes(byte[] pdfBytes, String prefix) {
        try {
            Path subDir = rootDir.resolve("offers").normalize();
            Files.createDirectories(subDir);
            String fileName = prefix + "_" + UUID.randomUUID() + ".pdf";
            Path target = subDir.resolve(fileName).normalize();
            if (!target.startsWith(subDir)) {
                throw new BadRequestException("Invalid target file path");
            }
            Files.write(target, pdfBytes);
            return fileName;
        } catch (IOException e) {
            throw new RuntimeException("Failed to save generated offer letter", e);
        }
    }

    private String store(MultipartFile file, String folder, Set<String> allowedExtensions, long maxSizeBytes, String errorMsg) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Uploaded file cannot be empty.");
        }
        if (file.getSize() > maxSizeBytes) {
            throw new BadRequestException(errorMsg);
        }
        String originalName = StringUtils.cleanPath(file.getOriginalFilename() != null ? file.getOriginalFilename() : "");
        if (originalName.contains("..")) {
            throw new BadRequestException("Invalid file name.");
        }
        String ext = getExtension(originalName);
        if (!allowedExtensions.contains(ext)) {
            throw new BadRequestException(errorMsg);
        }

        String storedName = UUID.randomUUID() + "." + ext;
        try {
            Path subDir = rootDir.resolve(folder).normalize();
            Files.createDirectories(subDir);
            Path targetLocation = subDir.resolve(storedName).normalize();
            if (!targetLocation.startsWith(subDir)) {
                throw new BadRequestException("Invalid file path.");
            }
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            return storedName;
        } catch (IOException ex) {
            throw new RuntimeException("Failed to store file: " + originalName, ex);
        }
    }

    public Resource loadFile(String folder, String fileName) {
        try {
            Path subDir = rootDir.resolve(folder).normalize();
            Path filePath = subDir.resolve(fileName).normalize();
            if (!filePath.startsWith(subDir) || !Files.exists(filePath)) {
                throw new ResourceNotFoundException("File not found: " + fileName);
            }
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new ResourceNotFoundException("File is not readable: " + fileName);
            }
            return resource;
        } catch (MalformedURLException ex) {
            throw new ResourceNotFoundException("Invalid file path: " + fileName);
        }
    }

    public void deleteQuietly(String folder, String fileName) {
        if (fileName == null || fileName.isBlank()) return;
        try {
            Path subDir = rootDir.resolve(folder).normalize();
            Path filePath = subDir.resolve(fileName).normalize();
            if (filePath.startsWith(subDir)) {
                Files.deleteIfExists(filePath);
            }
        } catch (IOException ignored) {
        }
    }

    private String getExtension(String filename) {
        int dotIdx = filename.lastIndexOf('.');
        if (dotIdx < 0 || dotIdx == filename.length() - 1) return "";
        return filename.substring(dotIdx + 1).toLowerCase();
    }
}

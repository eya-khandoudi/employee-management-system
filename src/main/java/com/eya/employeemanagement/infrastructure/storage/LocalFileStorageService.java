package com.eya.employeemanagement.infrastructure.storage;

import com.eya.employeemanagement.application.port.out.FileStoragePort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class LocalFileStorageService implements FileStoragePort {

    @Value("${app.upload-dir:uploads}")
    private String uploadDir;

    @Override
    public String storeProfilePicture(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is required");
        }
        Path dir = Paths.get(uploadDir, "profile-pictures");
        Files.createDirectories(dir);
        String original = file.getOriginalFilename();
        String ext = "bin";
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf('.') + 1).toLowerCase();
        }
        String name = UUID.randomUUID() + "." + ext;
        Path target = dir.resolve(name);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        return "profile-pictures/" + name;
    }
}

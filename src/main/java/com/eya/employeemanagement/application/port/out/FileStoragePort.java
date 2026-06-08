package com.eya.employeemanagement.application.port.out;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/** Outbound port: profile picture storage (Dependency Inversion). */
public interface FileStoragePort {

    String storeProfilePicture(MultipartFile file) throws IOException;
}

package com.example.app.service.impl;

import com.example.app.config.StorageConfig;
import com.example.app.exception.FileStorageException;
import com.example.app.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
//@Service
@RequiredArgsConstructor
public class FileStorageServiceImpl implements FileStorageService {

    private final StorageConfig storageProperties;

    @Override
    public String uploadFile(MultipartFile file) {
        try {
            Path uploadPath = Paths.get(storageProperties.getUploadDir());
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            Path destination = uploadPath.resolve(file.getOriginalFilename());
            Files.copy(file.getInputStream(),
                    destination,
                    StandardCopyOption.REPLACE_EXISTING);
            log.info("Uploaded {}", file.getOriginalFilename());

            return file.getOriginalFilename();
        } catch (IOException e) {
            throw new FileStorageException("Upload failed");
        }
    }

    @Override
    public Resource downloadFile(String filename) {
        try {
            Path path = Paths.get(storageProperties.getUploadDir())
                    .resolve(filename);
            Resource resource = new UrlResource(path.toUri());
            if (!resource.exists()) {
                throw new FileStorageException("File not found");
            }
            return resource;
        } catch (Exception e) {
            throw new FileStorageException("Download failed");
        }
    }

    @Override
    public List<String> listFiles() {
        try {
            return Files.list(Paths.get(storageProperties.getUploadDir()))
                    .map(Path::getFileName)
                    .map(Path::toString)
                    .collect(Collectors.toList());
        } catch (IOException e) {
            throw new FileStorageException("Unable to list files");
        }
    }

    @Override
    public void deleteFile(String filename) {
        try {

            Files.deleteIfExists(
                    Paths.get(storageProperties.getUploadDir())
                            .resolve(filename));

            log.info("Deleted {}", filename);

        } catch (IOException e) {
            throw new FileStorageException("Delete failed");
        }
    }
}

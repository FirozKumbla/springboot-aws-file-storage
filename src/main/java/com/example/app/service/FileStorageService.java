package com.example.app.service;

import org.springframework.web.multipart.MultipartFile;

import org.springframework.core.io.Resource;

import java.util.List;

public interface FileStorageService {
    String uploadFile(MultipartFile file);

    Resource downloadFile(String filename);

    List<String> listFiles();

    void deleteFile(String filename);
}

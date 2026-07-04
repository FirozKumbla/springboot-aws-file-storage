package com.example.app.service.impl;

import com.example.app.exception.FileStorageException;
import com.example.app.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.io.IOException;
import java.util.List;

@Slf4j
@Service
@Primary
@RequiredArgsConstructor
public class S3FileStorageServiceImpl implements FileStorageService {

    private final S3Client s3Client;

    @Value("${aws.s3.bucket-name}")
    private String bucketName;

    @Override
    public String uploadFile(MultipartFile file) {
        try {
            PutObjectRequest request =
                    PutObjectRequest.builder()
                            .bucket(bucketName)
                            .key(file.getOriginalFilename())
                            .contentType(file.getContentType())
                            .build();
            s3Client.putObject(
                    request,
                    RequestBody.fromBytes(file.getBytes())
            );
            log.info("Uploaded {} to S3", file.getOriginalFilename());
            return file.getOriginalFilename();
        } catch (IOException e) {
            throw new FileStorageException(e.getMessage());
        }
    }

    @Override
    public Resource downloadFile(String filename) {
        GetObjectRequest request =
                GetObjectRequest.builder()
                        .bucket(bucketName)
                        .key(filename)
                        .build();
        ResponseBytes<GetObjectResponse> bytes =
                s3Client.getObjectAsBytes(request);
        return new ByteArrayResource(bytes.asByteArray());
    }

    @Override
    public List<String> listFiles() {
        ListObjectsV2Response response =
                s3Client.listObjectsV2(
                        ListObjectsV2Request.builder()
                                .bucket(bucketName)
                                .build()
                );
        return response.contents()
                .stream()
                .map(S3Object::key)
                .toList();
    }

    @Override
    public void deleteFile(String filename) {
        s3Client.deleteObject(
                DeleteObjectRequest.builder()
                        .bucket(bucketName)
                        .key(filename)
                        .build()
        );
        log.info("Deleted {} from S3", filename);
    }

}
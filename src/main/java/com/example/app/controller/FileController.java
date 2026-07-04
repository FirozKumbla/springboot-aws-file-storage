package com.example.app.controller;

import com.example.app.dto.ApiResponseDTO;
import com.example.app.service.FileStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Tag(name = "File API", description = "Operations for managing files in Amazon S3")
@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final FileStorageService fileStorageService;

    @GetMapping("/hello")
    public String hello() {
        return "Hello AWS!";
    }

    @Operation(
            summary = "Upload a file",
            description = "Uploads a file to Amazon S3"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Upload successful"),
            @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponseDTO> upload(@RequestParam("file") MultipartFile file) {
        String filename = fileStorageService.uploadFile(file);
        return ResponseEntity.ok(
                new ApiResponseDTO(true, filename + " uploaded successfully"));
    }

    @Operation(summary = "List all files")
    @GetMapping
    public ResponseEntity<List<String>> listFiles() {
        return ResponseEntity.ok(fileStorageService.listFiles());
    }

    @Operation(summary = "Download a file")
    @GetMapping("/download/{filename}")
    public ResponseEntity<Resource> download(@PathVariable String filename) {
        Resource resource = fileStorageService.downloadFile(filename);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + filename + "\"")
                .body(resource);
    }

    @Operation(summary = "Delete a file")
    @DeleteMapping("/{filename}")
    public ResponseEntity<ApiResponseDTO> delete(@PathVariable String filename) {
        fileStorageService.deleteFile(filename);
        return ResponseEntity.ok(
                new ApiResponseDTO(true, "Deleted successfully"));
    }

}

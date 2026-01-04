package com.example.taskscheduler.controller;

import com.example.taskscheduler.service.JobService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@RestController
@RequestMapping("/api/uploads")
@RequiredArgsConstructor
public class FileController {

    private final JobService jobService;
    private static final String UPLOAD_DIR = "uploads/";

    @PostMapping
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file) throws IOException {
        Files.createDirectories(Paths.get(UPLOAD_DIR));

        String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path targetLocation = Paths.get(UPLOAD_DIR + filename);
        Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

        // Submit Image Processing Job
        jobService.submitJob(filename, 2, "IMAGE"); // Default priority 2

        return ResponseEntity.ok(filename);
    }

    @GetMapping("/{filename:.+}")
    public ResponseEntity<Resource> serveFile(@PathVariable String filename) {
        try {
            Path file = Paths.get(UPLOAD_DIR).resolve(filename);
            Resource resource = new UrlResource(java.util.Objects.requireNonNull(file.toUri()));

            if (resource.exists() || resource.isReadable()) {
                return ResponseEntity.ok()
                        .contentType(java.util.Objects.requireNonNull(MediaType.IMAGE_PNG)) // Assuming PNG for
                                                                                            // simplicity/demo
                        .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}

package com.ss.fss.controller;

import com.ss.fss.entity.FileMetadata;
import com.ss.fss.service.FileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;


@RestController
@RequestMapping(FileApiController.ROUTE_FILE_API)
public class FileApiController {

    @Autowired
    private FileService fileService;

    public static final String ROUTE_FILE_API = "/api/files";
    public static final String BASE_DOWNLOAD_FILE_URL = "/download/{id}";
    public static final String BASE_UPLOAD_FILES_URL = "/upload";

    @GetMapping
    public ResponseEntity<?> getAllFiles (){
        return ResponseEntity.ok(fileService.findAllFile());
    }

    @GetMapping(BASE_DOWNLOAD_FILE_URL)
    public ResponseEntity<?> getFile (@PathVariable("id") Long fileId){
        if (fileId == null || fileId <= 0) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid file ID"));
        }
        Optional<FileMetadata> fileMetadata = fileService.findFileById(fileId);
        if (fileMetadata.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Path filePath = fileService.getFilePath(fileMetadata.get());
        if (!Files.exists(filePath) || !Files.isRegularFile(filePath)) {
            return ResponseEntity.notFound().build();
        }
        Resource resource = new FileSystemResource(filePath);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(fileMetadata.get().getMimeType()));
        headers.setContentDisposition(ContentDisposition.builder("attachment")
                .filename(fileMetadata.get().getOriginalFileName())
                .build());
        return ResponseEntity.ok().headers(headers).body(resource);
    }

    @PostMapping(BASE_UPLOAD_FILES_URL)
    public ResponseEntity<?> uploadFiles (@RequestParam("files") MultipartFile[] files){
        if (files == null || files.length == 0) {
            return ResponseEntity.badRequest().body(Map.of("error", "No files provided for upload"));
        }
        return ResponseEntity.ok(fileService.saveFileProcess(files));
    }

    @DeleteMapping
    public ResponseEntity<?> deleteFiles(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "No file IDs provided for deletion"));
        }
        return ResponseEntity.ok(fileService.deleteFilesProcess(ids));
    }
}

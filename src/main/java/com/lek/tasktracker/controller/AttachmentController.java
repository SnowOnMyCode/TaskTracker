package com.lek.tasktracker.controller;

import com.lek.tasktracker.dto.AttachmentResponse;
import com.lek.tasktracker.entity.Attachment;
import com.lek.tasktracker.service.AttachmentService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api")
public class AttachmentController {

    private final AttachmentService attachmentService;

    public AttachmentController(AttachmentService attachmentService) {
        this.attachmentService = attachmentService;
    }

    @PostMapping("/tasks/{taskId}/attachments")
    public ResponseEntity<AttachmentResponse> upload(@PathVariable Long taskId,
                                                     @RequestParam("file") MultipartFile file) {
        Attachment saved = attachmentService.store(taskId, file);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved));
    }

    @GetMapping("/tasks/{taskId}/attachments")
    public List<AttachmentResponse> list(@PathVariable Long taskId) {
        return attachmentService.getByTask(taskId).stream().map(this::toResponse).toList();
    }

    @GetMapping("/attachments/{id}")
    public ResponseEntity<byte[]> download(@PathVariable Long id) {
        Attachment a = attachmentService.getById(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(a.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + a.getFileName() + "\"")
                .body(a.getFileData());
    }

    private AttachmentResponse toResponse(Attachment a) {
        return new AttachmentResponse(a.getId(), a.getFileName(), a.getContentType(),
                a.getFileSize(), a.getUploadedAt());
    }
}
package com.bp.bp.controller;

import com.bp.bp.dto.UploadResponse;
import com.bp.bp.service.StatementService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/statements")
public class StatementController {

    private final StatementService statementService;

    public StatementController(StatementService statementService) {
        this.statementService = statementService;
    }

    @PostMapping("/upload")
    public UploadResponse upload(@RequestParam Long userId, @RequestParam("file") MultipartFile file) {
        return statementService.upload(userId, file);
    }
}
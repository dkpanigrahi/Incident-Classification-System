package com.deepak.incidentclassifier.web;

import com.deepak.incidentclassifier.service.DocumentService;
import com.deepak.incidentclassifier.web.dto.DocumentResultResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentResultResponse processDocument(
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam(value = "rawText", required = false) String rawText) {
        return documentService.processDocument(file, rawText);
    }

    @GetMapping("/{id}/results")
    public DocumentResultResponse getDocumentResults(@PathVariable Long id) {
        return documentService.getDocumentResults(id);
    }
}

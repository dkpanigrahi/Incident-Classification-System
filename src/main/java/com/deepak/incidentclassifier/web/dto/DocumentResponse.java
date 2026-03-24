package com.deepak.incidentclassifier.web.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DocumentResponse {
    private Long id;
    private String originalText;
    private String createdAt;
}

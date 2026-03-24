package com.deepak.incidentclassifier.web.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ClassifiedTextResponse {
    private Long id;
    private String textChunk;
    private String assignedTopic;
    private Double confidenceScore;
    private String classificationSource;
}

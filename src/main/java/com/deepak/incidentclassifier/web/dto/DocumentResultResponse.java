package com.deepak.incidentclassifier.web.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class DocumentResultResponse {
    private DocumentResponse document;
    private List<ClassifiedTextResponse> classifiedTexts;
}

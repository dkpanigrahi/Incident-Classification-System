package com.deepak.incidentclassifier.service.dto;

import com.deepak.incidentclassifier.domain.ClassificationSource;
import com.deepak.incidentclassifier.domain.Topic;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ClassificationOutcome {
    private Topic assignedTopic;
    private Double confidenceScore;
    private ClassificationSource classificationSource;
}

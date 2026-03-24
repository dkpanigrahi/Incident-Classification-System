package com.deepak.incidentclassifier.web.dto;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class TopicResponse {
    private Long id;
    private String title;
    private List<String> keywords;
}

package com.deepak.incidentclassifier.web.dto;

import lombok.Builder;
import lombok.Data;
import java.util.Map;

@Data
@Builder
public class DashboardResponse {
    private long totalDocuments;
    private long totalChunks;
    private Map<String, Long> topicDistribution;
}

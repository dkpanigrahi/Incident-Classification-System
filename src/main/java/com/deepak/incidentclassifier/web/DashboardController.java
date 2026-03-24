package com.deepak.incidentclassifier.web;

import com.deepak.incidentclassifier.repository.ClassifiedTextRepository;
import com.deepak.incidentclassifier.repository.DocumentRepository;
import com.deepak.incidentclassifier.web.dto.DashboardResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DocumentRepository documentRepository;
    private final ClassifiedTextRepository classifiedTextRepository;

    @GetMapping
    public DashboardResponse getDashboard() {
        long totalDocuments = documentRepository.count();
        long totalChunks = classifiedTextRepository.count();
        
        List<Object[]> distributionRaw = classifiedTextRepository.findTopicDistribution();
        Map<String, Long> distribution = distributionRaw.stream()
                .collect(Collectors.toMap(
                        row -> (String) row[0],
                        row -> ((Number) row[1]).longValue()
                ));

        return DashboardResponse.builder()
                .totalDocuments(totalDocuments)
                .totalChunks(totalChunks)
                .topicDistribution(distribution)
                .build();
    }
}

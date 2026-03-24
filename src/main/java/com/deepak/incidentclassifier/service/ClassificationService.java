package com.deepak.incidentclassifier.service;

import com.deepak.incidentclassifier.domain.ClassificationSource;
import com.deepak.incidentclassifier.domain.Topic;
import com.deepak.incidentclassifier.service.dto.ClassificationOutcome;
import com.deepak.incidentclassifier.service.dto.ClassificationResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClassificationService {

    private final GroqClient groqClient;

    @Value("${app.classification.llm-confidence-threshold}")
    private double llmConfidenceThreshold;

    @Value("${app.classification.hybrid.keyword-weight}")
    private double keywordWeight;

    @Value("${app.classification.hybrid.llm-weight}")
    private double llmWeight;

    public ClassificationOutcome classifySentence(String sentence, List<Topic> allTopics) {
        if (sentence == null || sentence.trim().isEmpty()) {
            return new ClassificationOutcome(null, 0.0, ClassificationSource.UNCLASSIFIED);
        }

        // STEP 1: Keyword-based classification
        ClassificationOutcome keywordOutcome = performKeywordClassification(sentence, allTopics);

        // STEP 2: LLM Fallback Check
        if (keywordOutcome.getConfidenceScore() == 0.0 || keywordOutcome.getAssignedTopic() == null || keywordOutcome.getConfidenceScore() < llmConfidenceThreshold) {
            log.info("Falling back to LLM for sentence: {}", truncate(sentence));
            
            List<String> topicTitles = allTopics.stream().map(Topic::getTitle).collect(Collectors.toList());
            ClassificationResult llmResult = groqClient.classifyText(sentence, topicTitles);
            
            if (llmResult != null && llmResult.getTopic() != null && !llmResult.getTopic().equalsIgnoreCase("UNCLASSIFIED")) {
                Topic llmTopic = allTopics.stream()
                        .filter(t -> t.getTitle().equalsIgnoreCase(llmResult.getTopic()))
                        .findFirst()
                        .orElse(null);

                if (llmTopic != null) {
                    double safeLlmConfidence = llmResult.getConfidence() != null ? llmResult.getConfidence() : 0.5;
                    double hybridScore = calculateHybridScore(keywordOutcome.getConfidenceScore(), safeLlmConfidence);
                    ClassificationSource finalSource = (keywordOutcome.getConfidenceScore() > 0) ? ClassificationSource.HYBRID : ClassificationSource.LLM;
                    return new ClassificationOutcome(llmTopic, hybridScore, finalSource);
                }
            }
        }

        if (keywordOutcome.getAssignedTopic() != null) {
            return keywordOutcome;
        }

        return new ClassificationOutcome(null, 0.0, ClassificationSource.UNCLASSIFIED);
    }

    private ClassificationOutcome performKeywordClassification(String sentence, List<Topic> allTopics) {
        String lowerSentence = sentence.toLowerCase();
        
        Topic bestTopic = null;
        double bestScore = 0.0;
        int ties = 0;

        for (Topic topic : allTopics) {
            long matchCount = topic.getKeywords().stream()
                    .filter(kw -> lowerSentence.contains(kw.toLowerCase()))
                    .count();

            if (matchCount > 0) {
                double score = (double) matchCount / topic.getKeywords().size();
                if (score > bestScore) {
                    bestScore = score;
                    bestTopic = topic;
                    ties = 0;
                } else if (score == bestScore) {
                    ties++;
                }
            }
        }

        if (bestScore == 0.0 || ties > 0) {
            return new ClassificationOutcome(null, 0.0, ClassificationSource.UNCLASSIFIED);
        }

        return new ClassificationOutcome(bestTopic, bestScore, ClassificationSource.KEYWORD);
    }

    private double calculateHybridScore(double keywordScore, double llmScore) {
        return (keywordScore * keywordWeight) + (llmScore * llmWeight);
    }

    private String truncate(String text) {
        return text.length() > 50 ? text.substring(0, 50) + "..." : text;
    }
}

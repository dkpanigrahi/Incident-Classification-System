package com.deepak.incidentclassifier.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.deepak.incidentclassifier.service.dto.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class GroqClient {

    private final WebClient webClient;
    private final String model;
    private final ObjectMapper objectMapper;

    public GroqClient(
            WebClient.Builder webClientBuilder,
            @Value("${app.groq.api-url}") String apiUrl,
            @Value("${app.groq.api-key}") String apiKey,
            @Value("${app.groq.model}") String model,
            ObjectMapper objectMapper) {
        
        this.webClient = webClientBuilder
                .baseUrl(apiUrl)
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .defaultHeader("Content-Type", "application/json")
                .build();
        this.model = model;
        this.objectMapper = objectMapper;
    }

    public ClassificationResult classifyText(String text, List<String> availableTopics) {
        String topicsString = availableTopics.stream()
                .map(t -> "- " + t)
                .collect(Collectors.joining("\n"));

        String prompt = String.format(
                "You are an AI system that classifies text into incident topics.\n\n" +
                "Topics:\n%s\n\n" +
                "Classify the following text into one topic.\n" +
                "If none match, return UNCLASSIFIED.\n\n" +
                "Text:\n%s\n\n" +
                "Return JSON:\n" +
                "{\n" +
                "  \"topic\": \"...\",\n" +
                "  \"confidence\": 0.0-1.0\n" +
                "}", topicsString, text);

        GroqRequest request = GroqRequest.builder()
                .model(this.model)
                .messages(List.of(
                        GroqMessage.builder().role("user").content(prompt).build()
                ))
                .responseFormat(GroqResponseFormat.builder().type("json_object").build())
                .build();

        try {
            GroqResponse response = webClient.post()
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(GroqResponse.class)
                    .block();

            if (response != null && response.getChoices() != null && !response.getChoices().isEmpty()) {
                String content = response.getChoices().get(0).getMessage().getContent();
                log.debug("Groq raw response: {}", content);
                return parseContent(content);
            }
        } catch (Exception e) {
            log.error("Failed to call Groq API for text classification", e);
        }
        
        return new ClassificationResult("UNCLASSIFIED", 0.0);
    }

    private ClassificationResult parseContent(String content) {
        try {
            return objectMapper.readValue(content, ClassificationResult.class);
        } catch (JsonProcessingException e) {
            log.error("Failed to parse Groq response JSON: {}", content, e);
            return new ClassificationResult("UNCLASSIFIED", 0.0);
        }
    }
}

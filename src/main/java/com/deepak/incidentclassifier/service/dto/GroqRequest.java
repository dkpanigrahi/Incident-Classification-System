package com.deepak.incidentclassifier.service.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroqRequest {
    private String model;
    private List<GroqMessage> messages;
    
    @JsonProperty("response_format")
    private GroqResponseFormat responseFormat;
}

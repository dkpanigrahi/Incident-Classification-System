package com.deepak.incidentclassifier.service.dto;

import lombok.Data;
import java.util.List;

@Data
public class GroqResponse {
    private List<GroqChoice> choices;
}

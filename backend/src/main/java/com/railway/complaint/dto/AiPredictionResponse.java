package com.railway.complaint.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiPredictionResponse {

    private String category;
    private String priority;
    private String department;

    @JsonProperty("confidence")
    @JsonAlias({"confidenceScore", "confidence_score"})
    private Double confidence;

    public Double getConfidenceScore() {
        return confidence;
    }

    public void setConfidenceScore(Double confidenceScore) {
        this.confidence = confidenceScore;
    }
}

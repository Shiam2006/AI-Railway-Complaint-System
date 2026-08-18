package com.railway.complaint.service;

import com.railway.complaint.dto.AiPredictionResponse;
import org.springframework.stereotype.Service;

@Service
public class AiClientService {

    private final ComplaintClassificationService classificationService;

    public AiClientService(ComplaintClassificationService classificationService) {
        this.classificationService = classificationService;
    }

    public AiPredictionResponse analyzeComplaint(String title, String description) {
        String fullText = (title != null ? title : "") + " " + (description != null ? description : "");
        return classificationService.predict(fullText.trim());
    }
}

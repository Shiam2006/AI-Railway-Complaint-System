package com.railway.complaint.controller;

import com.railway.complaint.dto.AiPredictRequest;
import com.railway.complaint.dto.AiPredictionResponse;
import com.railway.complaint.dto.ComplaintRequest;
import com.railway.complaint.service.AiClientService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiTestController {

    private final AiClientService aiClientService;

    public AiTestController(AiClientService aiClientService) {
        this.aiClientService = aiClientService;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Collections.singletonMap("status", "UP"));
    }

    @PostMapping("/predict")
    public ResponseEntity<AiPredictionResponse> predict(@RequestBody AiPredictRequest request) {
        String text = request.getText();
        AiPredictionResponse response = aiClientService.analyzeComplaint("", text);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/test-predict")
    public ResponseEntity<AiPredictionResponse> testPredict(@RequestBody ComplaintRequest request) {
        AiPredictionResponse response = aiClientService.analyzeComplaint(request.getTitle(), request.getDescription());
        return ResponseEntity.ok(response);
    }
}

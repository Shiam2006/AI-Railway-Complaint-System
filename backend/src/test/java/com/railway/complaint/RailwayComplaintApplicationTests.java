package com.railway.complaint;

import com.railway.complaint.dto.AiPredictionResponse;
import com.railway.complaint.service.ComplaintClassificationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(locations = "classpath:application-test.properties")
class RailwayComplaintApplicationTests {

    @Autowired
    private ComplaintClassificationService aiService;

    @Test
    void contextLoads() {
        assertNotNull(aiService, "AI Classification Service should be instantiated");
    }

    @Test
    void testAiClassificationCoachProblem() {
        AiPredictionResponse response = aiService.predict("AC is not working in coach B3 and temperature inside coach is extremely hot");
        assertNotNull(response);
        assertEquals("COACH_PROBLEM", response.getCategory());
        assertEquals("HIGH", response.getPriority());
        assertEquals("Coach Maintenance", response.getDepartment());
        assertTrue(response.getConfidenceScore() >= 0.70, "Confidence should be >= 0.70");
    }

    @Test
    void testAiClassificationCatering() {
        AiPredictionResponse response = aiService.predict("Food served in pantry meal is cold stale and spoiled");
        assertNotNull(response);
        assertEquals("CATERING", response.getCategory());
        assertEquals("Catering Services", response.getDepartment());
    }

    @Test
    void testAiClassificationCleanliness() {
        AiPredictionResponse response = aiService.predict("Washroom and toilet in coach S4 is extremely dirty and stinking");
        assertNotNull(response);
        assertEquals("CLEANLINESS", response.getCategory());
        assertEquals("Housekeeping", response.getDepartment());
    }
}

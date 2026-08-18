package com.railway.complaint.service;

import com.railway.complaint.dto.AnalyticsResponse;
import com.railway.complaint.repository.ComplaintRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AnalyticsService {

    private final ComplaintRepository complaintRepository;

    public AnalyticsService(ComplaintRepository complaintRepository) {
        this.complaintRepository = complaintRepository;
    }

    public AnalyticsResponse getDashboardAnalytics() {
        // Total count
        long total = complaintRepository.count();

        // Pending = SUBMITTED + UNDER_REVIEW (PENDING is legacy; include all "awaiting" states)
        long submitted = complaintRepository.countByStatus("SUBMITTED");
        long underReview = complaintRepository.countByStatus("UNDER_REVIEW");
        long legacyPending = complaintRepository.countByStatus("PENDING");
        long totalPending = submitted + underReview + legacyPending;

        // Active / resolved statuses
        long inProgress = complaintRepository.countByStatus("IN_PROGRESS");
        long resolved = complaintRepository.countByStatus("RESOLVED");
        long rejected = complaintRepository.countByStatus("REJECTED");

        // Priority count
        long highPriority = complaintRepository.countByPriority("HIGH");

        // Category distribution
        Map<String, Long> categoryMap = new HashMap<>();
        List<Object[]> catResults = complaintRepository.countComplaintsByCategory();
        for (Object[] row : catResults) {
            if (row[0] != null) {
                categoryMap.put((String) row[0], (Long) row[1]);
            }
        }

        // Priority distribution
        Map<String, Long> priorityMap = new HashMap<>();
        List<Object[]> priResults = complaintRepository.countComplaintsByPriority();
        for (Object[] row : priResults) {
            if (row[0] != null) {
                priorityMap.put((String) row[0], (Long) row[1]);
            }
        }

        // Department workload — use department field (always populated by AI)
        Map<String, Long> deptMap = new HashMap<>();
        List<Object[]> deptResults = complaintRepository.countComplaintsByDepartment();
        for (Object[] row : deptResults) {
            if (row[0] != null && !((String) row[0]).isBlank()) {
                deptMap.put((String) row[0], (Long) row[1]);
            }
        }

        return AnalyticsResponse.builder()
                .totalComplaints(total)
                .pendingComplaints(totalPending)
                .inProgressComplaints(inProgress)
                .resolvedComplaints(resolved)
                .rejectedComplaints(rejected)
                .highPriorityComplaints(highPriority)
                .categoryCounts(categoryMap)
                .priorityCounts(priorityMap)
                .departmentCounts(deptMap)
                .build();
    }
}

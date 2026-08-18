package com.railway.complaint.controller;

import com.railway.complaint.dto.AnalyticsResponse;
import com.railway.complaint.dto.ComplaintResponse;
import com.railway.complaint.dto.NotificationResponse;
import com.railway.complaint.dto.StatusUpdateRequest;
import com.railway.complaint.model.User;
import com.railway.complaint.service.AnalyticsService;
import com.railway.complaint.service.ComplaintService;
import com.railway.complaint.service.NotificationService;
import com.railway.complaint.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class AdminController {

    private final AnalyticsService analyticsService;
    private final ComplaintService complaintService;
    private final NotificationService notificationService;
    private final UserService userService;

    public AdminController(AnalyticsService analyticsService,
                           ComplaintService complaintService,
                           NotificationService notificationService,
                           UserService userService) {
        this.analyticsService = analyticsService;
        this.complaintService = complaintService;
        this.notificationService = notificationService;
        this.userService = userService;
    }

    @GetMapping("/dashboard/stats")
    public ResponseEntity<AnalyticsResponse> getStats() {
        return ResponseEntity.ok(analyticsService.getDashboardAnalytics());
    }

    @GetMapping("/complaints")
    public ResponseEntity<List<ComplaintResponse>> getComplaints(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String department) {
        return ResponseEntity.ok(complaintService.searchAndFilterComplaints(query, status, priority, category, department));
    }

    @GetMapping("/complaints/{id}")
    public ResponseEntity<ComplaintResponse> getComplaintById(@PathVariable Long id) {
        return ResponseEntity.ok(complaintService.getComplaintById(id));
    }

    @PutMapping("/complaints/{id}/status")
    public ResponseEntity<ComplaintResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request,
            Authentication authentication) {
        String adminEmail = authentication != null ? authentication.getName() : "admin@railway.gov.in";
        return ResponseEntity.ok(complaintService.updateStatus(id, request, adminEmail));
    }

    @PutMapping("/complaints/{id}/priority")
    public ResponseEntity<ComplaintResponse> updatePriority(
            @PathVariable Long id,
            @RequestBody StatusUpdateRequest request,
            Authentication authentication) {
        String adminEmail = authentication != null ? authentication.getName() : "admin@railway.gov.in";
        if (request.getStatus() == null || request.getStatus().isBlank()) {
            ComplaintResponse existing = complaintService.getComplaintById(id);
            request.setStatus(existing.getStatus());
        }
        return ResponseEntity.ok(complaintService.updateStatus(id, request, adminEmail));
    }

    @PutMapping("/complaints/{id}/department")
    public ResponseEntity<ComplaintResponse> updateDepartment(
            @PathVariable Long id,
            @RequestBody StatusUpdateRequest request,
            Authentication authentication) {
        String adminEmail = authentication != null ? authentication.getName() : "admin@railway.gov.in";
        if (request.getStatus() == null || request.getStatus().isBlank()) {
            ComplaintResponse existing = complaintService.getComplaintById(id);
            request.setStatus(existing.getStatus());
        }
        return ResponseEntity.ok(complaintService.updateStatus(id, request, adminEmail));
    }

    @GetMapping("/notifications")
    public ResponseEntity<List<NotificationResponse>> getNotifications(Authentication authentication) {
        User user = userService.getUserByEmail(authentication.getName());
        return ResponseEntity.ok(notificationService.getUserNotifications(user.getId()));
    }
}

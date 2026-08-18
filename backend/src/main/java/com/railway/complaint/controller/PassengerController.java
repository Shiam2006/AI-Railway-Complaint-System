package com.railway.complaint.controller;

import com.railway.complaint.dto.ComplaintResponse;
import com.railway.complaint.dto.NotificationResponse;
import com.railway.complaint.model.User;
import com.railway.complaint.service.ComplaintService;
import com.railway.complaint.service.NotificationService;
import com.railway.complaint.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/passenger")
@PreAuthorize("isAuthenticated()")
public class PassengerController {

    private final ComplaintService complaintService;
    private final NotificationService notificationService;
    private final UserService userService;

    public PassengerController(ComplaintService complaintService,
                               NotificationService notificationService,
                               UserService userService) {
        this.complaintService = complaintService;
        this.notificationService = notificationService;
        this.userService = userService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard(Authentication authentication) {
        String email = authentication.getName();
        List<ComplaintResponse> complaints = complaintService.getMyComplaints(email);
        User user = userService.getUserByEmail(email);
        List<NotificationResponse> notifications = notificationService.getUserNotifications(user.getId());

        long total = complaints.size();
        long pending = complaints.stream().filter(c -> c.getStatus().equalsIgnoreCase("SUBMITTED") || c.getStatus().equalsIgnoreCase("PENDING") || c.getStatus().equalsIgnoreCase("UNDER_REVIEW")).count();
        long inProgress = complaints.stream().filter(c -> c.getStatus().equalsIgnoreCase("IN_PROGRESS")).count();
        long resolved = complaints.stream().filter(c -> c.getStatus().equalsIgnoreCase("RESOLVED")).count();

        Map<String, Object> response = new HashMap<>();
        response.put("totalComplaints", total);
        response.put("pendingComplaints", pending);
        response.put("inProgressComplaints", inProgress);
        response.put("resolvedComplaints", resolved);
        response.put("recentComplaints", complaints);
        response.put("notifications", notifications);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/complaints")
    public ResponseEntity<List<ComplaintResponse>> getComplaints(Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(complaintService.getMyComplaints(email));
    }

    @GetMapping("/complaints/{id}")
    public ResponseEntity<ComplaintResponse> getComplaintById(@PathVariable Long id, Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(complaintService.getComplaintByIdAndUser(id, email));
    }

    @GetMapping("/notifications")
    public ResponseEntity<List<NotificationResponse>> getNotifications(Authentication authentication) {
        User user = userService.getUserByEmail(authentication.getName());
        return ResponseEntity.ok(notificationService.getUserNotifications(user.getId()));
    }
}

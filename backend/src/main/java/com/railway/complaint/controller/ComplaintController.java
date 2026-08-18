package com.railway.complaint.controller;

import com.railway.complaint.dto.ComplaintRequest;
import com.railway.complaint.dto.ComplaintResponse;
import com.railway.complaint.dto.StatusUpdateRequest;
import com.railway.complaint.service.ComplaintService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {

    private final ComplaintService complaintService;

    public ComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    @PostMapping
    public ResponseEntity<ComplaintResponse> createComplaint(
            @Valid @RequestBody ComplaintRequest request,
            Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(complaintService.createComplaint(request, email));
    }

    @GetMapping("/my")
    public ResponseEntity<List<ComplaintResponse>> getMyComplaints(Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(complaintService.getMyComplaints(email));
    }

    @GetMapping("/all")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<List<ComplaintResponse>> getAllComplaints() {
        return ResponseEntity.ok(complaintService.getAllComplaints());
    }

    @GetMapping("/track/{trackingNumber}")
    public ResponseEntity<ComplaintResponse> getByTrackingNumber(@PathVariable String trackingNumber) {
        return ResponseEntity.ok(complaintService.getComplaintByTrackingNumber(trackingNumber));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ComplaintResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(complaintService.getComplaintById(id));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ComplaintResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request,
            Authentication authentication) {
        String adminEmail = authentication != null ? authentication.getName() : "admin@railway.gov.in";
        return ResponseEntity.ok(complaintService.updateStatus(id, request, adminEmail));
    }
}

package com.railway.complaint.service;

import com.railway.complaint.dto.*;
import com.railway.complaint.model.Complaint;
import com.railway.complaint.model.ComplaintStatusHistory;
import com.railway.complaint.model.User;
import com.railway.complaint.repository.ComplaintRepository;
import com.railway.complaint.repository.ComplaintStatusHistoryRepository;
import com.railway.complaint.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final ComplaintStatusHistoryRepository historyRepository;
    private final AiClientService aiClientService;
    private final NotificationService notificationService;
    private final UserService userService;
    private final UserRepository userRepository;

    public ComplaintService(ComplaintRepository complaintRepository,
                            ComplaintStatusHistoryRepository historyRepository,
                            AiClientService aiClientService,
                            NotificationService notificationService,
                            UserService userService,
                            UserRepository userRepository) {
        this.complaintRepository = complaintRepository;
        this.historyRepository = historyRepository;
        this.aiClientService = aiClientService;
        this.notificationService = notificationService;
        this.userService = userService;
        this.userRepository = userRepository;
    }

    @Transactional
    public ComplaintResponse createComplaint(ComplaintRequest request, String userEmail) {
        User passenger = userService.getUserByEmail(userEmail);

        // Run Java AI classification
        AiPredictionResponse aiResult = aiClientService.analyzeComplaint(request.getTitle(), request.getDescription());

        // Generate dynamic sequential tracking number: RC-2026-000001
        long nextId = complaintRepository.count() + 1;
        String trackingNumber = String.format("RC-%d-%06d", LocalDateTime.now().getYear(), nextId);

        Complaint complaint = Complaint.builder()
                .trackingNumber(trackingNumber)
                .title(request.getTitle())
                .description(request.getDescription())
                .trainNumber(request.getTrainNumber())
                .trainName(request.getTrainName())
                .pnrNumber(request.getPnrNumber())
                .journeyDate(request.getJourneyDate())
                .coachNumber(request.getCoachNumber())
                .seatNumber(request.getSeatNumber())
                .category(aiResult.getCategory())
                .priority(aiResult.getPriority())
                .department(aiResult.getDepartment())
                .confidenceScore(aiResult.getConfidenceScore())
                .status("SUBMITTED")
                .assignedDepartment(aiResult.getDepartment())
                .passenger(passenger)
                .build();

        Complaint saved = complaintRepository.save(complaint);

        // Save status history record
        ComplaintStatusHistory history = ComplaintStatusHistory.builder()
                .complaint(saved)
                .oldStatus(null)
                .newStatus("SUBMITTED")
                .changedBy(passenger.getEmail())
                .remark("Complaint submitted successfully by passenger")
                .build();
        historyRepository.save(history);

        // Send passenger notification
        notificationService.createNotification(
                passenger,
                saved,
                "Complaint Registered",
                "Your complaint " + trackingNumber + " has been successfully submitted."
        );

        // Send admin notification
        List<User> admins = userRepository.findByRole("ROLE_ADMIN");
        for (User admin : admins) {
            notificationService.createNotification(
                    admin,
                    saved,
                    "New Complaint Received",
                    "New complaint " + trackingNumber + " received."
            );
        }

        return mapToDto(saved);
    }

    public List<ComplaintResponse> getMyComplaints(String userEmail) {
        User passenger = userService.getUserByEmail(userEmail);
        return complaintRepository.findByPassengerIdOrderByCreatedAtDesc(passenger.getId())
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public List<ComplaintResponse> getAllComplaints() {
        return complaintRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public ComplaintResponse getComplaintByTrackingNumber(String trackingNumber) {
        Complaint complaint = complaintRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new RuntimeException("Complaint not found with number: " + trackingNumber));
        return mapToDto(complaint);
    }

    public ComplaintResponse getComplaintById(Long id) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Complaint not found with ID: " + id));
        return mapToDto(complaint);
    }

    public ComplaintResponse getComplaintByIdAndUser(Long id, String userEmail) {
        User passenger = userService.getUserByEmail(userEmail);
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Complaint not found with ID: " + id));

        if (!complaint.getPassenger().getId().equals(passenger.getId())) {
            throw new RuntimeException("Access denied: You can only view your own complaints.");
        }
        return mapToDto(complaint);
    }

    @Transactional
    public ComplaintResponse updateStatus(Long complaintId, StatusUpdateRequest request, String adminEmail) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new RuntimeException("Complaint not found with ID: " + complaintId));

        String oldStatus = complaint.getStatus();
        String newStatus = request.getStatus().toUpperCase();

        complaint.setStatus(newStatus);
        if (request.getAssignedDepartment() != null && !request.getAssignedDepartment().isBlank()) {
            complaint.setAssignedDepartment(request.getAssignedDepartment());
        }
        if (request.getDepartment() != null && !request.getDepartment().isBlank()) {
            complaint.setDepartment(request.getDepartment());
            complaint.setAssignedDepartment(request.getDepartment());
        }
        if (request.getPriority() != null && !request.getPriority().isBlank()) {
            complaint.setPriority(request.getPriority().toUpperCase());
        }
        if (request.getAdminRemark() != null) {
            complaint.setAdminRemark(request.getAdminRemark());
        }

        Complaint updated = complaintRepository.save(complaint);

        // Record history entry
        ComplaintStatusHistory history = ComplaintStatusHistory.builder()
                .complaint(updated)
                .oldStatus(oldStatus)
                .newStatus(newStatus)
                .changedBy(adminEmail != null ? adminEmail : "Admin")
                .remark(request.getAdminRemark() != null ? request.getAdminRemark() : "Status updated by admin")
                .build();
        historyRepository.save(history);

        // Send passenger notification
        String msg = newStatus.equals("RESOLVED")
                ? "Complaint " + updated.getTrackingNumber() + " has been resolved."
                : "Complaint " + updated.getTrackingNumber() + " status changed to " + newStatus + ".";

        notificationService.createNotification(
                updated.getPassenger(),
                updated,
                "Complaint Status Updated",
                msg
        );

        return mapToDto(updated);
    }

    public List<ComplaintResponse> searchAndFilterComplaints(String query, String status, String priority, String category, String department) {
        return complaintRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(c -> {
                    if (query != null && !query.isBlank()) {
                        String q = query.toLowerCase();
                        boolean matchNum = c.getTrackingNumber() != null && c.getTrackingNumber().toLowerCase().contains(q);
                        boolean matchPnr = c.getPnrNumber() != null && c.getPnrNumber().toLowerCase().contains(q);
                        boolean matchTrain = c.getTrainNumber() != null && c.getTrainNumber().toLowerCase().contains(q);
                        boolean matchEmail = c.getPassenger() != null && c.getPassenger().getEmail().toLowerCase().contains(q);
                        if (!matchNum && !matchPnr && !matchTrain && !matchEmail) return false;
                    }
                    if (status != null && !status.isBlank() && !status.equalsIgnoreCase("ALL")) {
                        if (!c.getStatus().equalsIgnoreCase(status)) return false;
                    }
                    if (priority != null && !priority.isBlank() && !priority.equalsIgnoreCase("ALL")) {
                        if (!c.getPriority().equalsIgnoreCase(priority)) return false;
                    }
                    if (category != null && !category.isBlank() && !category.equalsIgnoreCase("ALL")) {
                        if (!c.getCategory().equalsIgnoreCase(category)) return false;
                    }
                    if (department != null && !department.isBlank() && !department.equalsIgnoreCase("ALL")) {
                        if (c.getDepartment() == null || !c.getDepartment().equalsIgnoreCase(department)) return false;
                    }
                    return true;
                })
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public ComplaintResponse mapToDto(Complaint c) {
        List<StatusHistoryDto> historyDtos = historyRepository.findByComplaintIdOrderByCreatedAtAsc(c.getId())
                .stream()
                .map(h -> StatusHistoryDto.builder()
                        .id(h.getId())
                        .oldStatus(h.getOldStatus())
                        .newStatus(h.getNewStatus())
                        .changedBy(h.getChangedBy())
                        .remark(h.getRemark())
                        .createdAt(h.getCreatedAt())
                        .build())
                .collect(Collectors.toList());

        return ComplaintResponse.builder()
                .id(c.getId())
                .trackingNumber(c.getTrackingNumber())
                .title(c.getTitle())
                .description(c.getDescription())
                .trainNumber(c.getTrainNumber())
                .trainName(c.getTrainName())
                .pnrNumber(c.getPnrNumber())
                .journeyDate(c.getJourneyDate())
                .coachNumber(c.getCoachNumber())
                .seatNumber(c.getSeatNumber())
                .category(c.getCategory())
                .priority(c.getPriority())
                .department(c.getDepartment())
                .confidenceScore(c.getConfidenceScore())
                .status(c.getStatus())
                .assignedDepartment(c.getAssignedDepartment())
                .adminRemark(c.getAdminRemark())
                .passengerId(c.getPassenger().getId())
                .passengerName(c.getPassenger().getFullName())
                .passengerEmail(c.getPassenger().getEmail())
                .passengerPhone(c.getPassenger().getPhoneNumber())
                .statusHistory(historyDtos)
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .build();
    }
}

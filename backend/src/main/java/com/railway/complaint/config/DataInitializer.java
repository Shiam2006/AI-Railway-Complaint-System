package com.railway.complaint.config;

import com.railway.complaint.model.Complaint;
import com.railway.complaint.model.ComplaintStatusHistory;
import com.railway.complaint.model.Notification;
import com.railway.complaint.model.User;
import com.railway.complaint.repository.ComplaintRepository;
import com.railway.complaint.repository.ComplaintStatusHistoryRepository;
import com.railway.complaint.repository.NotificationRepository;
import com.railway.complaint.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ComplaintRepository complaintRepository;
    private final ComplaintStatusHistoryRepository historyRepository;
    private final NotificationRepository notificationRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                            ComplaintRepository complaintRepository,
                            ComplaintStatusHistoryRepository historyRepository,
                            NotificationRepository notificationRepository,
                            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.complaintRepository = complaintRepository;
        this.historyRepository = historyRepository;
        this.notificationRepository = notificationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        User admin = userRepository.findByEmail("admin@railway.gov.in").orElse(null);
        if (admin == null) {
            admin = User.builder()
                    .fullName("System Admin")
                    .email("admin@railway.gov.in")
                    .password(passwordEncoder.encode("admin123"))
                    .phoneNumber("9876543210")
                    .role("ROLE_ADMIN")
                    .build();
            admin = userRepository.save(admin);
        }

        User passenger = userRepository.findByEmail("passenger@example.com").orElse(null);
        if (passenger == null) {
            passenger = User.builder()
                    .fullName("Rajesh Kumar")
                    .email("passenger@example.com")
                    .password(passwordEncoder.encode("passenger123"))
                    .phoneNumber("9123456789")
                    .role("ROLE_PASSENGER")
                    .build();
            passenger = userRepository.save(passenger);
        }

        if (complaintRepository.count() == 0) {
            Complaint c1 = Complaint.builder()
                    .trackingNumber("RC-2026-000001")
                    .title("AC cooling failed in Coach B2")
                    .description("The AC unit in coach B2 has stopped functioning since afternoon. Temperature inside is extremely hot.")
                    .trainNumber("12951")
                    .trainName("Mumbai Rajdhani Express")
                    .pnrNumber("2415896321")
                    .journeyDate("2026-08-15")
                    .coachNumber("B2")
                    .seatNumber("34")
                    .category("COACH_PROBLEM")
                    .priority("HIGH")
                    .department("Coach Maintenance")
                    .confidenceScore(0.95)
                    .status("SUBMITTED")
                    .assignedDepartment("Coach Maintenance")
                    .passenger(passenger)
                    .build();

            Complaint c2 = Complaint.builder()
                    .trackingNumber("RC-2026-000002")
                    .title("Cold and stale food served in Rajdhani")
                    .description("Dinner served in coach A1 was stale and cold. Quality of catering has degraded significantly.")
                    .trainNumber("12431")
                    .trainName("Trivandrum Rajdhani")
                    .pnrNumber("8529631470")
                    .journeyDate("2026-08-14")
                    .coachNumber("A1")
                    .seatNumber("12")
                    .category("CATERING")
                    .priority("MEDIUM")
                    .department("Catering Services")
                    .confidenceScore(0.89)
                    .status("IN_PROGRESS")
                    .assignedDepartment("Catering Services")
                    .passenger(passenger)
                    .build();

            Complaint c3 = Complaint.builder()
                    .trackingNumber("RC-2026-000003")
                    .title("Unclean washroom in Sleeper Coach S4")
                    .description("Washroom is filthy and tap water is exhausted in coach S4.")
                    .trainNumber("12626")
                    .trainName("Kerala Express")
                    .pnrNumber("9632587410")
                    .journeyDate("2026-08-13")
                    .coachNumber("S4")
                    .seatNumber("55")
                    .category("CLEANLINESS")
                    .priority("HIGH")
                    .department("Housekeeping")
                    .confidenceScore(0.96)
                    .status("RESOLVED")
                    .assignedDepartment("Housekeeping")
                    .adminRemark("Cleanliness crew dispatched at next junction stop.")
                    .passenger(passenger)
                    .build();

            c1 = complaintRepository.save(c1);
            c2 = complaintRepository.save(c2);
            c3 = complaintRepository.save(c3);

            // History for c1
            historyRepository.save(ComplaintStatusHistory.builder()
                    .complaint(c1)
                    .oldStatus(null)
                    .newStatus("SUBMITTED")
                    .changedBy(passenger.getEmail())
                    .remark("Complaint submitted successfully.")
                    .build());

            // History for c2
            historyRepository.save(ComplaintStatusHistory.builder()
                    .complaint(c2)
                    .oldStatus(null)
                    .newStatus("SUBMITTED")
                    .changedBy(passenger.getEmail())
                    .remark("Complaint submitted successfully.")
                    .build());

            historyRepository.save(ComplaintStatusHistory.builder()
                    .complaint(c2)
                    .oldStatus("SUBMITTED")
                    .newStatus("IN_PROGRESS")
                    .changedBy(admin.getEmail())
                    .remark("Dispatched to IRCTC catering supervisor.")
                    .build());

            // History for c3
            historyRepository.save(ComplaintStatusHistory.builder()
                    .complaint(c3)
                    .oldStatus("SUBMITTED")
                    .newStatus("IN_PROGRESS")
                    .changedBy(admin.getEmail())
                    .remark("Dispatched to OBHS team.")
                    .build());

            historyRepository.save(ComplaintStatusHistory.builder()
                    .complaint(c3)
                    .oldStatus("IN_PROGRESS")
                    .newStatus("RESOLVED")
                    .changedBy(admin.getEmail())
                    .remark("Washroom cleaned and water refilled at junction station.")
                    .build());

            // Initial Notifications
            notificationRepository.save(Notification.builder()
                    .user(passenger)
                    .complaint(c1)
                    .title("Complaint Registered")
                    .message("Your complaint RC-2026-000001 has been successfully submitted.")
                    .isRead(false)
                    .build());

            notificationRepository.save(Notification.builder()
                    .user(admin)
                    .complaint(c1)
                    .title("New Complaint Received")
                    .message("New complaint RC-2026-000001 received.")
                    .isRead(false)
                    .build());

            notificationRepository.save(Notification.builder()
                    .user(passenger)
                    .complaint(c2)
                    .title("Complaint Status Updated")
                    .message("Complaint RC-2026-000002 status changed to IN_PROGRESS.")
                    .isRead(false)
                    .build());

            notificationRepository.save(Notification.builder()
                    .user(passenger)
                    .complaint(c3)
                    .title("Complaint Resolved")
                    .message("Complaint RC-2026-000003 has been resolved.")
                    .isRead(true)
                    .build());
        }
    }
}

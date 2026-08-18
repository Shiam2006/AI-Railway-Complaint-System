package com.railway.complaint.repository;

import com.railway.complaint.model.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long>, JpaSpecificationExecutor<Complaint> {

    Optional<Complaint> findByTrackingNumber(String trackingNumber);

    List<Complaint> findByPassengerIdOrderByCreatedAtDesc(Long passengerId);

    List<Complaint> findAllByOrderByCreatedAtDesc();

    long countByStatus(String status);

    long countByCategory(String category);

    long countByPriority(String priority);

    @Query("SELECT c.category, COUNT(c) FROM Complaint c GROUP BY c.category")
    List<Object[]> countComplaintsByCategory();

    @Query("SELECT c.priority, COUNT(c) FROM Complaint c GROUP BY c.priority")
    List<Object[]> countComplaintsByPriority();

    @Query("SELECT COALESCE(c.assignedDepartment, c.department, 'Unassigned'), COUNT(c) FROM Complaint c GROUP BY COALESCE(c.assignedDepartment, c.department, 'Unassigned')")
    List<Object[]> countComplaintsByDepartment();
}

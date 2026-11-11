
package com.atlasrh.repository;

import com.atlasrh.model.LeaveRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface LeaveRequestRepository
        extends JpaRepository<LeaveRequest, Long> {

    List<LeaveRequest> findByEmployeId(Long employeId);

    List<LeaveRequest> findByStatus(String status);

    List<LeaveRequest> findByEmployeIdAndStatusIn(
            Long employeId, List<String> statuses);

    List<LeaveRequest> findByEmployeManagerIdAndStatus(
            Long managerId, String status);

    List<LeaveRequest> findByEmployeIdOrderByDateDebutDesc(Long employeId);
    List<LeaveRequest> findByEmployeIdAndTypeCongeIdAndStatusAndDateDebutBetween(
            Long employeId,
            Long typeCongeId,
            String status,
            LocalDate debutAnnee,
            LocalDate finAnnee
    );
}

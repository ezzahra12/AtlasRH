
package com.atlasrh.repository;

import com.atlasrh.model.LeaveType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LeaveTypeRepository
        extends JpaRepository<LeaveType, Long> {

    Optional<LeaveType> findByNom(String nom);

    boolean existsByNom(String nom);
}

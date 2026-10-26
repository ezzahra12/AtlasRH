
package com.atlasrh.repository;

import com.atlasrh.model.Contrat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ContratRepository
        extends JpaRepository<Contrat, Long> {

    List<Contrat> findByEmployeId(Long employeId);

    List<Contrat> findByEmployeIdOrderByDateDebutDesc(
            Long employeId);
}

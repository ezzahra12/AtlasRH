
package com.atlasrh.repository;

import com.atlasrh.model.Employe;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmployeRepository extends JpaRepository<Employe, Long> {

    Optional<Employe> findByMatricule(String matricule);

    Optional<Employe> findByEmail(String email);

    List<Employe> findByDepartementId(Long departementId);

    List<Employe> findByManagerId(Long managerId);
}

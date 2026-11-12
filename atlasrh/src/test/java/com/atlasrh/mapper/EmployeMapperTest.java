package com.atlasrh.mapper;

import com.atlasrh.dto.EmployeRequestDto;
import com.atlasrh.dto.EmployeResponseDto;
import com.atlasrh.model.Departement;
import com.atlasrh.model.Employe;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class EmployeMapperTest {

    @Test
    public void devraitMapperUnEmployeAvecDepartementEtManager() {
        Departement departement = new Departement();
        departement.setId(3L);
        departement.setNom("Informatique");

        Employe manager = new Employe();
        manager.setId(7L);
        manager.setPrenom("Karim");
        manager.setNom("Haddad");

        Employe employe = new Employe();
        employe.setId(1L);
        employe.setMatricule("EMP001");
        employe.setPrenom("Sara");
        employe.setNom("Amrani");
        employe.setEmail("sara.amrani@atlasrh.com");
        employe.setPoste("Développeuse");
        employe.setDateEmbauche(LocalDate.of(2024, 1, 15));
        employe.setDepartement(departement);
        employe.setManager(manager);

        EmployeResponseDto dto = EmployeMapper.toResponse(employe);

        assertEquals(1L, dto.getId());
        assertEquals("EMP001", dto.getMatricule());
        assertEquals("Sara", dto.getPrenom());
        assertEquals("Amrani", dto.getNom());
        assertEquals("sara.amrani@atlasrh.com", dto.getEmail());
        assertEquals(3L, dto.getDepartementId());
        assertEquals("Informatique", dto.getDepartementNom());
        assertEquals(7L, dto.getManagerId());
        assertEquals("Karim Haddad", dto.getManagerNomComplet());
    }

    @Test
    public void devraitMapperUnEmployeSansDepartementNiManager() {
        Employe employe = new Employe();
        employe.setId(2L);
        employe.setPrenom("Ali");
        employe.setNom("Benali");

        EmployeResponseDto dto = EmployeMapper.toResponse(employe);

        assertEquals(2L, dto.getId());
        assertNull(dto.getDepartementId());
        assertNull(dto.getDepartementNom());
        assertNull(dto.getManagerId());
        assertNull(dto.getManagerNomComplet());
    }

    @Test
    public void devraitRetournerNullPourUnNomCompletSansEmploye() {
        assertNull(EmployeMapper.nomComplet(null));
    }

    @Test
    public void devraitCopierLesChampsSimplesDansLentite() {
        EmployeRequestDto dto = new EmployeRequestDto();
        dto.setMatricule("EMP002");
        dto.setPrenom("Ali");
        dto.setNom("Benali");
        dto.setEmail("ali.benali@atlasrh.com");
        dto.setPoste("Analyste");
        dto.setDateEmbauche(LocalDate.of(2025, 3, 1));

        Employe employe = EmployeMapper.toEntity(dto);

        assertEquals("EMP002", employe.getMatricule());
        assertEquals("Ali", employe.getPrenom());
        assertEquals("Benali", employe.getNom());
        assertEquals("ali.benali@atlasrh.com", employe.getEmail());
        assertEquals("Analyste", employe.getPoste());
        assertEquals(LocalDate.of(2025, 3, 1), employe.getDateEmbauche());
    }
}

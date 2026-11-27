package com.atlasrh.repository;

import com.atlasrh.model.*;
import com.atlasrh.support.PostgresTestConfiguration;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(showSql = false)
@Import(PostgresTestConfiguration.class)
@ActiveProfiles("test")
class AtlasRhRepositoryTest {
    @Autowired EntityManager entityManager;
    @Autowired EmployeRepository employees;
    @Autowired ContratRepository contracts;
    @Autowired LeaveTypeRepository leaveTypes;
    @Autowired LeaveRequestRepository leaves;

    private Employe manager;
    private Employe firstReport;
    private Employe secondReport;
    private Employe outsider;
    private Departement engineering;

    @BeforeEach
    void persistEmployees() {
        engineering = department("Engineering");
        Departement finance = department("Finance");
        manager = employee("E01", engineering, null);
        firstReport = employee("E02", engineering, manager);
        secondReport = employee("E03", finance, manager);
        outsider = employee("E04", finance, null);
    }

    @Test
    void findsEmployeeByExactEmployeeNumber() {
        // Given
        flushAndClear();
        // When / Then
        assertThat(employees.findByMatricule("E02")).map(Employe::getId).contains(firstReport.getId());
        assertThat(employees.findByMatricule("E0")).isEmpty();
    }

    @Test
    void findsEmployeeByExactEmail() {
        // Given
        flushAndClear();
        // When / Then
        assertThat(employees.findByEmail("E03@example.test")).map(Employe::getId).contains(secondReport.getId());
        assertThat(employees.findByEmail("absent@example.test")).isEmpty();
    }

    @Test
    void filtersEmployeesByDepartment() {
        // Given
        flushAndClear();
        // When / Then
        assertThat(employees.findByDepartementId(engineering.getId())).extracting(Employe::getId)
                .containsExactlyInAnyOrder(manager.getId(), firstReport.getId());
    }

    @Test
    void filtersEmployeesByDirectManagerAcrossDepartments() {
        // Given
        flushAndClear();
        // When / Then
        assertThat(employees.findByManagerId(manager.getId())).extracting(Employe::getId)
                .containsExactlyInAnyOrder(firstReport.getId(), secondReport.getId());
        assertThat(employees.findByManagerId(outsider.getId())).isEmpty();
    }

    @Test
    void paginatesEmployeesInDescendingEmployeeNumberOrder() {
        // Given
        flushAndClear();
        var first = PageRequest.of(0, 2, Sort.by(Sort.Direction.DESC, "matricule"));
        // When
        var page = employees.findAll(first);
        var nextPage = employees.findAll(first.next());
        // Then
        assertThat(page.getTotalElements()).isEqualTo(4);
        assertThat(page.getTotalPages()).isEqualTo(2);
        assertThat(page.getContent()).extracting(Employe::getMatricule).containsExactly("E04", "E03");
        assertThat(nextPage.getContent()).extracting(Employe::getMatricule).containsExactly("E02", "E01");
        assertThat(employees.findAll(first.withPage(2))).isEmpty();
    }

    @Test
    void returnsOnlyRequestedEmployeesContractsNewestFirst() {
        // Given
        LocalDate start = LocalDate.of(2024, 1, 1);
        Contrat older = contract(firstReport, start);
        Contrat newer = contract(firstReport, start.plusYears(1));
        contract(secondReport, start.plusYears(2));
        flushAndClear();
        // When / Then
        assertThat(contracts.findByEmployeIdOrderByDateDebutDesc(firstReport.getId()))
                .extracting(Contrat::getId).containsExactly(newer.getId(), older.getId());
        assertThat(contracts.findByEmployeId(manager.getId())).isEmpty();
    }

    @Test
    void findsLeaveTypeByExactName() {
        // Given
        LeaveType annual = leaveType("Annual");
        leaveType("Annual special");
        flushAndClear();
        // When / Then
        assertThat(leaveTypes.findByNom("Annual")).map(LeaveType::getId).contains(annual.getId());
        assertThat(leaveTypes.existsByNom("Annual")).isTrue();
        assertThat(leaveTypes.existsByNom("Unpaid")).isFalse();
    }

    @Test
    void includesBothYearBoundariesAndExcludesUnrelatedLeavesFromBalanceQuery() {
        // Given
        LocalDate from = LocalDate.of(2024, 1, 1);
        LocalDate until = LocalDate.of(2024, 12, 31);
        LeaveType annual = leaveType("Annual");
        LeaveType unpaid = leaveType("Unpaid");
        LeaveRequest firstDay = leave(firstReport, annual, "ACCEPTEE", from);
        LeaveRequest lastDay = leave(firstReport, annual, "ACCEPTEE", until);
        leave(firstReport, annual, "ACCEPTEE", from.minusDays(1));
        leave(firstReport, annual, "ACCEPTEE", until.plusDays(1));
        leave(firstReport, annual, "EN_ATTENTE", from);
        leave(firstReport, unpaid, "ACCEPTEE", from);
        leave(secondReport, annual, "ACCEPTEE", from);
        flushAndClear();
        // When
        var result = leaves.findByEmployeIdAndTypeCongeIdAndStatusAndDateDebutBetween(
                firstReport.getId(), annual.getId(), "ACCEPTEE", from, until);
        // Then
        assertThat(result).extracting(LeaveRequest::getId)
                .containsExactlyInAnyOrder(firstDay.getId(), lastDay.getId());
    }

    @Test
    void selectsOnlyPendingRequestsOfDirectReports() {
        // Given
        var annual = leaveType("Annual");
        var day = LocalDate.of(2024, 6, 3);
        var first = leave(firstReport, annual, "EN_ATTENTE", day);
        var second = leave(secondReport, annual, "EN_ATTENTE", day);
        leave(firstReport, annual, "REFUSEE", day);
        leave(outsider, annual, "EN_ATTENTE", day);
        flushAndClear();
        // When / Then
        assertThat(leaves.findByEmployeManagerIdAndStatus(manager.getId(), "EN_ATTENTE"))
                .extracting(LeaveRequest::getId).containsExactlyInAnyOrder(first.getId(), second.getId());
    }

    @Test
    void selectsOnlyRequestedStatusesForEmployee() {
        // Given
        var annual = leaveType("Annual");
        var day = LocalDate.of(2024, 6, 3);
        var pending = leave(firstReport, annual, "EN_ATTENTE", day);
        var approved = leave(firstReport, annual, "ACCEPTEE", day.plusWeeks(1));
        leave(firstReport, annual, "REFUSEE", day.plusWeeks(2));
        leave(secondReport, annual, "ACCEPTEE", day);
        flushAndClear();
        // When / Then
        assertThat(leaves.findByEmployeIdAndStatusIn(firstReport.getId(), List.of("EN_ATTENTE", "ACCEPTEE")))
                .extracting(LeaveRequest::getId).containsExactlyInAnyOrder(pending.getId(), approved.getId());
    }

    @Test
    void sortsEmployeeLeaveHistoryByStartDateDescending() {
        // Given
        var annual = leaveType("Annual");
        var day = LocalDate.of(2024, 6, 3);
        var earlier = leave(firstReport, annual, "REFUSEE", day);
        var later = leave(firstReport, annual, "ACCEPTEE", day.plusWeeks(1));
        leave(secondReport, annual, "ACCEPTEE", day.plusWeeks(2));
        flushAndClear();
        // When / Then
        assertThat(leaves.findByEmployeIdOrderByDateDebutDesc(firstReport.getId()))
                .extracting(LeaveRequest::getId).containsExactly(later.getId(), earlier.getId());
    }

    @Test
    void returnsOnlyLeavesWithRequestedStatus() {
        // Given
        var annual = leaveType("Annual");
        var day = LocalDate.of(2024, 6, 3);
        var refused = leave(firstReport, annual, "REFUSEE", day);
        leave(firstReport, annual, "ACCEPTEE", day.plusWeeks(1));
        flushAndClear();
        // When / Then
        assertThat(leaves.findByStatus("REFUSEE")).extracting(LeaveRequest::getId).containsExactly(refused.getId());
        assertThat(leaves.findByStatus("ANNULEE")).isEmpty();
    }

    private Departement department(String name) {
        Departement department = new Departement();
        department.setNom(name);
        entityManager.persist(department);
        return department;
    }

    private Employe employee(String number, Departement department, Employe manager) {
        Employe employee = new Employe();
        employee.setMatricule(number);
        employee.setEmail(number + "@example.test");
        employee.setPrenom("Sam");
        employee.setNom("Lee");
        employee.setDepartement(department);
        employee.setManager(manager);
        entityManager.persist(employee);
        return employee;
    }

    private Contrat contract(Employe employee, LocalDate start) {
        Contrat contract = new Contrat();
        contract.setEmploye(employee);
        contract.setType("CDD");
        contract.setDateDebut(start);
        contract.setDateFin(start.plusMonths(6));
        contract.setSalaireBrut(BigDecimal.valueOf(3000));
        entityManager.persist(contract);
        return contract;
    }

    private LeaveType leaveType(String name) {
        LeaveType type = new LeaveType();
        type.setNom(name);
        type.setJoursParAn(25);
        entityManager.persist(type);
        return type;
    }

    private LeaveRequest leave(Employe employee, LeaveType type, String status, LocalDate start) {
        LeaveRequest leave = new LeaveRequest();
        leave.setEmploye(employee);
        leave.setTypeConge(type);
        leave.setStatus(status);
        leave.setDateDebut(start);
        leave.setDateFin(start);
        entityManager.persist(leave);
        return leave;
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }
}

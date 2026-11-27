package com.atlasrh.integration;

import com.atlasrh.support.PostgresTestConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;
import tools.jackson.databind.json.JsonMapper;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(PostgresTestConfiguration.class)
@ActiveProfiles("test")
@Sql(statements = {"DELETE FROM leave_request", "DELETE FROM leave_type", "DELETE FROM employee",
        "DELETE FROM department"}, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class AtlasRhIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired JsonMapper json;

    @Test
    void approvesEmployeeLeaveAndPersistsDecisionAndBalance() throws Exception {
        // Given
        long departmentId = createDepartment("Engineering");
        long managerId = createEmployee("MANAGER", departmentId, null);
        long employeeId = createEmployee("REPORT", departmentId, managerId);
        long typeId = createdId(post("/api/types-conges").contentType(APPLICATION_JSON)
                .content("""
                        {"nom":"Annual","joursParAn":25}
                        """));
        LocalDate today = LocalDate.now();
        LocalDate start = today.with(TemporalAdjusters.next(DayOfWeek.FRIDAY));
        LocalDate end = start.plusDays(3);
        long requestId = createdId(post("/api/demandes-conges").contentType(APPLICATION_JSON)
                .content("""
                        {"employeId":%d,"typeCongeId":%d,"dateDebut":"%s","dateFin":"%s"}
                        """.formatted(employeeId, typeId, start, end)));

        // When / Then
        mvc.perform(patch("/api/demandes-conges/{id}/accepter", requestId).contentType(APPLICATION_JSON)
                        .content("""
                                {"managerId":%d,"comment":"Approved by manager"}
                                """.formatted(managerId)))
                .andExpectAll(status().isOk(), jsonPath("$.id").value(requestId),
                        jsonPath("$.status").value("ACCEPTEE"), jsonPath("$.nbJoursOuvres").value(2),
                        jsonPath("$.comment").value("Approved by manager"));

        // Independent SQL query observes committed data, not a managed JPA instance.
        var row = jdbc.queryForMap("SELECT * FROM leave_request WHERE id = ?", requestId);
        assertThat(row).containsEntry("status", "ACCEPTEE").containsEntry("comment", "Approved by manager")
                .containsEntry("employee_id", employeeId).containsEntry("leave_type_id", typeId);
        mvc.perform(get("/api/employes/{id}/soldes-conges", employeeId))
                .andExpectAll(status().isOk(), jsonPath("$[0].typeCongeId").value(typeId),
                        jsonPath("$[0].joursRestants").value(start.getYear() == today.getYear() ? 23 : 25));
    }

    @Test
    void refusesDeletionOfDepartmentWithEmployeesAndPreservesTheirRelationship() throws Exception {
        // Given
        long departmentId = createDepartment("Finance");
        long employeeId = createEmployee("FINANCE", departmentId, null);

        // When / Then: PostgreSQL rejects the delete; the current advice maps it to 500.
        mvc.perform(delete("/api/departements/{id}", departmentId))
                .andExpectAll(status().isInternalServerError(), jsonPath("$.status").value(500),
                        result -> assertThat(result.getResolvedException()).isInstanceOf(DataIntegrityViolationException.class)
                                .hasStackTraceContaining("fk_employee_department"));

        assertThat(jdbc.queryForObject("""
                SELECT d.name FROM department d JOIN employee e ON e.department_id = d.id
                WHERE d.id = ? AND e.id = ?
                """, String.class, departmentId, employeeId)).isEqualTo("Finance");
    }

    private long createDepartment(String name) throws Exception {
        return createdId(post("/api/departements").contentType(APPLICATION_JSON)
                .content("""
                        {"nom":"%s"}
                        """.formatted(name)));
    }

    private long createEmployee(String number, long departmentId, Long managerId) throws Exception {
        return createdId(post("/api/employes").contentType(APPLICATION_JSON).content("""
                {"matricule":"%1$s","prenom":"Sam","nom":"Lee","email":"%1$s@example.test",
                 "dateEmbauche":"2024-01-15","departementId":%2$d,"managerId":%3$s}
                """.formatted(number, departmentId, managerId)));
    }

    private long createdId(RequestBuilder request) throws Exception {
        String response = mvc.perform(request)
                .andExpectAll(status().isOk(), content().contentTypeCompatibleWith(APPLICATION_JSON),
                        jsonPath("$.id").isNumber())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(response).path("id").asLong();
    }
}

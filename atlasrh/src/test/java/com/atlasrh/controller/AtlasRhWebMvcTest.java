package com.atlasrh.controller;

import com.atlasrh.dto.*;
import com.atlasrh.exception.BadRequestException;
import com.atlasrh.exception.ConflictException;
import com.atlasrh.exception.NotFoundException;
import com.atlasrh.service.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest({DepartementController.class, EmployeController.class, ContratController.class,
        LeaveRequestController.class, LeaveTypeController.class})
class AtlasRhWebMvcTest {
    private static final String DEPARTMENTS = "/api/departements";
    private static final String EMPLOYEES = "/api/employes";
    private static final String CONTRACTS = "/api/contrats";
    private static final String TYPES = "/api/types-conges";
    private static final String LEAVES = "/api/demandes-conges";
    private static final LocalDate DATE = LocalDate.of(2024, 1, 15);
    private static final String DEPARTMENT = """
            {"nom":"Engineering","description":"Platform"}
            """;
    private static final String EMPLOYEE = """
            {"matricule":"E-7","prenom":"Sam","nom":"Lee","email":"sam@example.test",
             "dateEmbauche":"2024-01-15","departementId":3,"managerId":9}
            """;
    private static final String CONTRACT = """
            {"type":"CDI","dateDebut":"2024-01-15","salaireBrut":3000,"employeId":7}
            """;
    private static final String TYPE = """
            {"nom":"Annual","joursParAn":25}
            """;
    private static final String LEAVE = """
            {"employeId":7,"typeCongeId":2,"dateDebut":"2024-01-15","dateFin":"2024-01-16"}
            """;
    private static final String DECISION = """
            {"managerId":9,"comment":"Reviewed"}
            """;

    @Autowired MockMvc mvc;
    @MockitoBean DepartementService departments;
    @MockitoBean EmployeService employees;
    @MockitoBean ContratService contracts;
    @MockitoBean LeaveTypeService types;
    @MockitoBean LeaveRequestService leaves;

    @Test
    void listsDepartmentsAsJsonArray() throws Exception {
        // Given
        when(departments.getAllDepartements()).thenReturn(List.of(department()));
        // When / Then
        expectJson(get(DEPARTMENTS), "$[0].nom", "Engineering");
    }

    @Test
    void createsDepartmentFromJson() throws Exception {
        // Given
        when(departments.createDepartement(argThat(dto -> "Engineering".equals(dto.getNom())
                && "Platform".equals(dto.getDescription())))).thenReturn(department());
        // When / Then
        expectJson(body(post(DEPARTMENTS), DEPARTMENT), "$.id", 3);
    }

    @Test
    void updatesDepartmentById() throws Exception {
        // Given
        when(departments.updateDepartement(eq(3L), argThat(dto -> "Engineering".equals(dto.getNom()))))
                .thenReturn(department());
        // When / Then
        expectJson(body(put(DEPARTMENTS + "/3"), DEPARTMENT), "$.description", "Platform");
    }

    @Test
    void deletesDepartmentById() throws Exception {
        // When / Then
        expectEmpty(delete(DEPARTMENTS + "/3"));
        verify(departments).deleteDepartement(3L);
    }

    @Test
    void listsEmployeesAsJsonArray() throws Exception {
        // Given
        when(employees.getAllEmployes()).thenReturn(List.of(employee()));
        // When / Then
        expectJson(get(EMPLOYEES), "$[0].matricule", "E-7");
    }

    @Test
    void returnsEmployeeByIdWithIsoHireDate() throws Exception {
        // Given
        when(employees.getEmployeById(7L)).thenReturn(employee());
        // When / Then
        expectJson(get(EMPLOYEES + "/7"), "$.dateEmbauche", "2024-01-15");
    }

    @Test
    void createsEmployeeWithDepartmentAndManager() throws Exception {
        // Given
        when(employees.createEmploye(argThat(dto -> "E-7".equals(dto.getMatricule())
                && DATE.equals(dto.getDateEmbauche()) && Long.valueOf(3).equals(dto.getDepartementId())
                && Long.valueOf(9).equals(dto.getManagerId())))).thenReturn(employee());
        // When / Then
        expectJson(body(post(EMPLOYEES), EMPLOYEE), "$.email", "sam@example.test");
    }

    @Test
    void updatesTheRequestedEmployee() throws Exception {
        // Given
        when(employees.updateEmploye(eq(7L), argThat(dto -> "sam@example.test".equals(dto.getEmail()))))
                .thenReturn(employee());
        // When / Then
        expectJson(body(put(EMPLOYEES + "/7"), EMPLOYEE), "$.id", 7);
    }

    @Test
    void deletesEmployeeById() throws Exception {
        // When / Then
        expectEmpty(delete(EMPLOYEES + "/7"));
        verify(employees).deleteEmploye(7L);
    }

    @Test
    void listsEmployeesByDepartment() throws Exception {
        // Given
        when(employees.getEmployesByDepartement(3L)).thenReturn(List.of(employee()));
        // When / Then
        expectJson(get(EMPLOYEES + "/departement/3"), "$[0].departementId", 3);
    }

    @Test
    void listsDirectReportsByManager() throws Exception {
        // Given
        when(employees.getEmployesByManager(9L)).thenReturn(List.of(employee()));
        // When / Then
        expectJson(get(EMPLOYEES + "/manager/9"), "$[0].managerId", 9);
    }

    @Test
    void returnsEmployeeLeaveBalances() throws Exception {
        // Given
        SoldeResponseDto balance = new SoldeResponseDto();
        balance.setJoursRestants(23L);
        when(leaves.getSoldesConges(7L)).thenReturn(List.of(balance));
        // When / Then
        expectJson(get(EMPLOYEES + "/7/soldes-conges"), "$[0].joursRestants", 23);
    }

    @Test
    void returnsEmployeeSeniority() throws Exception {
        // Given
        AncienneteResponseDto seniority = new AncienneteResponseDto();
        seniority.setAnnees(2);
        seniority.setMois(3);
        seniority.setDateEmbauche(DATE);
        when(employees.getAnciennete(7L)).thenReturn(seniority);
        // When / Then
        mvc.perform(get(EMPLOYEES + "/7/anciennete"))
                .andExpectAll(status().isOk(), content().contentTypeCompatibleWith(APPLICATION_JSON),
                        jsonPath("$.annees").value(2), jsonPath("$.mois").value(3),
                        jsonPath("$.dateEmbauche").value("2024-01-15"));
    }

    @Test
    void listsContractsAsJsonArray() throws Exception {
        // Given
        when(contracts.getAllContrats()).thenReturn(List.of(contract()));
        // When / Then
        expectJson(get(CONTRACTS), "$[0].type", "CDI");
    }

    @Test
    void returnsContractByIdWithNumericSalary() throws Exception {
        // Given
        when(contracts.getContratById(4L)).thenReturn(contract());
        // When / Then
        expectJson(get(CONTRACTS + "/4"), "$.salaireBrut", 3000);
    }

    @Test
    void createsContractFromJson() throws Exception {
        // Given
        when(contracts.createContrat(argThat(dto -> "CDI".equals(dto.getType())
                && DATE.equals(dto.getDateDebut()) && Long.valueOf(7).equals(dto.getEmployeId()))))
                .thenReturn(contract());
        // When / Then
        expectJson(body(post(CONTRACTS), CONTRACT), "$.id", 4);
    }

    @Test
    void listsEmployeeContractHistory() throws Exception {
        // Given
        when(contracts.getHistoriqueEmploye(7L)).thenReturn(List.of(contract()));
        // When / Then
        expectJson(get(CONTRACTS + "/employe/7"), "$[0].employeId", 7);
    }

    @Test
    void terminatesContractById() throws Exception {
        // Given
        ContratResponseDto ended = contract();
        ended.setDateFin(DATE.plusDays(5));
        when(contracts.terminerContrat(4L)).thenReturn(ended);
        // When / Then
        expectJson(patch(CONTRACTS + "/4/terminer"), "$.dateFin", "2024-01-20");
    }

    @Test
    void listsLeaveTypesAsJsonArray() throws Exception {
        // Given
        when(types.getAll()).thenReturn(List.of(leaveType()));
        // When / Then
        expectJson(get(TYPES), "$[0].nom", "Annual");
    }

    @Test
    void returnsLeaveTypeById() throws Exception {
        // Given
        when(types.getById(2L)).thenReturn(leaveType());
        // When / Then
        expectJson(get(TYPES + "/2"), "$.joursParAn", 25);
    }

    @Test
    void createsLeaveTypeFromJson() throws Exception {
        // Given
        when(types.create(argThat(dto -> "Annual".equals(dto.getNom())
                && Integer.valueOf(25).equals(dto.getJoursParAn())))).thenReturn(leaveType());
        // When / Then
        expectJson(body(post(TYPES), TYPE), "$.id", 2);
    }

    @Test
    void updatesLeaveTypeById() throws Exception {
        // Given
        when(types.update(eq(2L), argThat(dto -> Integer.valueOf(25).equals(dto.getJoursParAn()))))
                .thenReturn(leaveType());
        // When / Then
        expectJson(body(put(TYPES + "/2"), TYPE), "$.joursParAn", 25);
    }

    @Test
    void deletesLeaveTypeById() throws Exception {
        // When / Then
        expectEmpty(delete(TYPES + "/2"));
        verify(types).delete(2L);
    }

    @Test
    void listsLeaveRequestsAsJsonArray() throws Exception {
        // Given
        when(leaves.getAll()).thenReturn(List.of(leave("EN_ATTENTE")));
        // When / Then
        expectJson(get(LEAVES), "$[0].id", 6);
    }

    @Test
    void returnsLeaveRequestById() throws Exception {
        // Given
        when(leaves.getById(6L)).thenReturn(leave("EN_ATTENTE"));
        // When / Then
        expectJson(get(LEAVES + "/6"), "$.nbJoursOuvres", 2);
    }

    @Test
    void createsPendingLeaveFromJson() throws Exception {
        // Given
        when(leaves.create(argThat(dto -> Long.valueOf(7).equals(dto.getEmployeId())
                && Long.valueOf(2).equals(dto.getTypeCongeId()) && DATE.equals(dto.getDateDebut()))))
                .thenReturn(leave("EN_ATTENTE"));
        // When / Then
        expectJson(body(post(LEAVES), LEAVE), "$.status", "EN_ATTENTE");
    }

    @Test
    void listsLeaveRequestsByEmployee() throws Exception {
        // Given
        when(leaves.getByEmploye(7L)).thenReturn(List.of(leave("EN_ATTENTE")));
        // When / Then
        expectJson(get(LEAVES + "/employe/7"), "$[0].employeId", 7);
    }

    @Test
    void listsLeaveRequestsByStatus() throws Exception {
        // Given
        when(leaves.getByStatus("ACCEPTEE")).thenReturn(List.of(leave("ACCEPTEE")));
        // When / Then
        expectJson(get(LEAVES + "/statut/ACCEPTEE"), "$[0].status", "ACCEPTEE");
    }

    @Test
    void listsPendingLeaveRequestsForManager() throws Exception {
        // Given
        when(leaves.getDemandesEnAttenteParManager(9L)).thenReturn(List.of(leave("EN_ATTENTE")));
        // When / Then
        expectJson(get(LEAVES + "/manager/9/en-attente"), "$[0].status", "EN_ATTENTE");
    }

    @Test
    void cancelsLeaveRequestById() throws Exception {
        // Given
        when(leaves.annuler(6L)).thenReturn(leave("ANNULEE"));
        // When / Then
        expectJson(patch(LEAVES + "/6/annuler"), "$.status", "ANNULEE");
    }

    @Test
    void approvesLeaveRequestWithManagerDecision() throws Exception {
        // Given
        when(leaves.accepter(eq(6L), argThat(dto -> Long.valueOf(9).equals(dto.getManagerId())
                && "Reviewed".equals(dto.getComment())))).thenReturn(leave("ACCEPTEE"));
        // When / Then
        expectJson(body(patch(LEAVES + "/6/accepter"), DECISION), "$.status", "ACCEPTEE");
    }

    @Test
    void refusesLeaveRequestWithRequiredComment() throws Exception {
        // Given
        when(leaves.refuser(eq(6L), argThat(dto -> Long.valueOf(9).equals(dto.getManagerId())
                && "Reviewed".equals(dto.getComment())))).thenReturn(leave("REFUSEE"));
        // When / Then
        expectJson(body(patch(LEAVES + "/6/refuser"), DECISION), "$.status", "REFUSEE");
    }

    @ParameterizedTest(name = "POST {0} rejects invalid {2}")
    @CsvSource(delimiter = '|', textBlock = """
            /api/departements   | {"nom":" "}                    | nom
            /api/employes       | {"email":"not-an-email"}      | email
            /api/contrats       | {"salaireBrut":-1}            | salaireBrut
            /api/types-conges   | {"nom":"Annual","joursParAn":-1} | joursParAn
            /api/demandes-conges | {"employeId":7,"typeCongeId":2} | dateFin
            """)
    void rejectsInvalidCreatePayloadBeforeCallingService(String path, String payload, String field) throws Exception {
        // When / Then
        mvc.perform(body(post(path), payload))
                .andExpectAll(status().isBadRequest(), content().contentTypeCompatibleWith(APPLICATION_JSON),
                        jsonPath("$.status").value(400), jsonPath("$.erreurs." + field).isString());
        verifyNoInteractions(departments, employees, contracts, types, leaves);
    }

    @Test
    void rejectsApprovalWithoutManager() throws Exception {
        // When / Then
        mvc.perform(body(patch(LEAVES + "/6/accepter"), "{}"))
                .andExpectAll(status().isBadRequest(), jsonPath("$.erreurs.managerId").isString());
        verifyNoInteractions(leaves);
    }

    @Test
    void returnsBadRequestForMalformedJson() throws Exception {
        // When / Then
        mvc.perform(body(post(DEPARTMENTS), "{"))
                .andExpectAll(status().isBadRequest(), jsonPath("$.status").value(400),
                        jsonPath("$.message").value("Le corps de la requête est invalide."));
        verifyNoInteractions(departments);
    }

    @Test
    void returnsConflictForDuplicateLeaveType() throws Exception {
        // Given
        when(types.create(any())).thenThrow(new ConflictException("Ce type de congé existe déjà."));
        // When / Then
        mvc.perform(body(post(TYPES), TYPE))
                .andExpectAll(status().isConflict(), content().contentTypeCompatibleWith(APPLICATION_JSON),
                        jsonPath("$.status").value(409), jsonPath("$.message").value("Ce type de congé existe déjà."),
                        jsonPath("$.erreurs").value(nullValue()));
    }

    @Test
    void returnsBadRequestForBusinessRuleViolation() throws Exception {
        // Given
        when(contracts.createContrat(any())).thenThrow(new BadRequestException("Dates du contrat invalides."));
        // When / Then
        mvc.perform(body(post(CONTRACTS), CONTRACT))
                .andExpectAll(status().isBadRequest(), jsonPath("$.status").value(400),
                        jsonPath("$.message").value("Dates du contrat invalides."));
    }

    @Test
    void returnsNotFoundWhenContractDoesNotExist() throws Exception {
        // Given
        when(contracts.getContratById(404L)).thenThrow(new NotFoundException("Contrat introuvable : 404"));
        // When / Then
        mvc.perform(get(CONTRACTS + "/404"))
                .andExpectAll(status().isNotFound(), content().contentTypeCompatibleWith(APPLICATION_JSON),
                        jsonPath("$.status").value(404), jsonPath("$.message").value("Contrat introuvable : 404"));
    }

    private void expectJson(MockHttpServletRequestBuilder request, String field, Object value) throws Exception {
        mvc.perform(request).andExpectAll(status().isOk(), content().contentTypeCompatibleWith(APPLICATION_JSON),
                jsonPath(field).value(value));
    }

    private void expectEmpty(MockHttpServletRequestBuilder request) throws Exception {
        mvc.perform(request).andExpectAll(status().isOk(), content().string(""));
    }

    private static MockHttpServletRequestBuilder body(MockHttpServletRequestBuilder request, String payload) {
        return request.contentType(APPLICATION_JSON).content(payload);
    }

    private static DepartementResponseDto department() {
        DepartementResponseDto dto = new DepartementResponseDto();
        dto.setId(3L);
        dto.setNom("Engineering");
        dto.setDescription("Platform");
        return dto;
    }

    private static EmployeResponseDto employee() {
        EmployeResponseDto dto = new EmployeResponseDto();
        dto.setId(7L);
        dto.setMatricule("E-7");
        dto.setEmail("sam@example.test");
        dto.setDateEmbauche(DATE);
        dto.setDepartementId(3L);
        dto.setManagerId(9L);
        return dto;
    }

    private static ContratResponseDto contract() {
        ContratResponseDto dto = new ContratResponseDto();
        dto.setId(4L);
        dto.setType("CDI");
        dto.setEmployeId(7L);
        dto.setSalaireBrut(new BigDecimal("3000"));
        return dto;
    }

    private static LeaveTypeResponseDto leaveType() {
        LeaveTypeResponseDto dto = new LeaveTypeResponseDto();
        dto.setId(2L);
        dto.setNom("Annual");
        dto.setJoursParAn(25);
        return dto;
    }

    private static LeaveRequestResponseDto leave(String status) {
        LeaveRequestResponseDto dto = new LeaveRequestResponseDto();
        dto.setId(6L);
        dto.setEmployeId(7L);
        dto.setNbJoursOuvres(2L);
        dto.setStatus(status);
        return dto;
    }
}

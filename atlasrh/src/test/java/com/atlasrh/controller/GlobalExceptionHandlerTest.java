package com.atlasrh.controller;

import com.atlasrh.exception.ForbiddenException;
import com.atlasrh.exception.GlobalExceptionHandler;
import com.atlasrh.exception.NotFoundException;
import com.atlasrh.service.EmployeService;
import com.atlasrh.service.LeaveRequestService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class GlobalExceptionHandlerTest {

    private EmployeService employeService;
    private LeaveRequestService leaveRequestService;
    private MockMvc mockMvcEmployes;
    private MockMvc mockMvcDemandes;

    @BeforeEach
    public void setUp() {
        employeService = mock(EmployeService.class);
        leaveRequestService = mock(LeaveRequestService.class);

        mockMvcEmployes = MockMvcBuilders
                .standaloneSetup(
                        new EmployeController(employeService, leaveRequestService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        mockMvcDemandes = MockMvcBuilders
                .standaloneSetup(new LeaveRequestController(leaveRequestService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    public void devraitRetourner400AvecErreursPourUnEmployeInvalide()
            throws Exception {
        String corps = """
                {
                  "prenom": "Jean",
                  "nom": "Dupont",
                  "email": "pas-un-email",
                  "dateEmbauche": "2024-01-15",
                  "departementId": 1
                }
                """;

        mockMvcEmployes.perform(post("/api/employes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corps))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.erreurs.matricule").exists())
                .andExpect(jsonPath("$.erreurs.email").exists());
    }

    @Test
    public void devraitRetourner400PourUnRefusSansCommentaire()
            throws Exception {
        String corps = """
                {
                  "managerId": 5
                }
                """;

        mockMvcDemandes.perform(patch("/api/demandes-conges/7/refuser")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corps))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs.comment").exists());
    }

    @Test
    public void devraitRetourner404PourUneRessourceIntrouvable() throws Exception {
        when(employeService.getEmployeById(99L))
                .thenThrow(new NotFoundException("Employé introuvable : 99"));

        mockMvcEmployes.perform(get("/api/employes/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message")
                        .value("Employé introuvable : 99"));
    }

    @Test
    public void devraitRetourner400PourUnArgumentInvalide() throws Exception {
        when(leaveRequestService.create(any()))
                .thenThrow(new IllegalArgumentException(
                        "Cette période chevauche une demande existante."));

        String corps = """
                {
                  "employeId": 1,
                  "typeCongeId": 2,
                  "dateDebut": "2026-12-01",
                  "dateFin": "2026-12-05"
                }
                """;

        mockMvcDemandes.perform(post("/api/demandes-conges")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corps))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Cette période chevauche une demande existante."));
    }

    @Test
    public void devraitRetourner403PourUnManagerNonAutorise() throws Exception {
        when(leaveRequestService.accepter(any(), any()))
                .thenThrow(new ForbiddenException(
                        "Seul le manager de l'employé peut traiter cette demande."));

        String corps = """
                {
                  "managerId": 5,
                  "comment": "OK"
                }
                """;

        mockMvcDemandes.perform(patch("/api/demandes-conges/7/accepter")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corps))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message")
                        .value("Seul le manager de l'employé peut traiter cette demande."));
    }

    @Test
    public void devraitRetourner409PourUnEtatInvalide() throws Exception {
        when(leaveRequestService.annuler(7L))
                .thenThrow(new IllegalStateException(
                        "Seules les demandes en attente peuvent être annulées."));

        mockMvcDemandes.perform(patch("/api/demandes-conges/7/annuler"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("Seules les demandes en attente peuvent être annulées."));
    }

    @Test
    public void devraitRetourner500PourUneErreurInattendue() throws Exception {
        when(employeService.getAllEmployes())
                .thenThrow(new RuntimeException("bug interne"));

        mockMvcEmployes.perform(get("/api/employes"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message")
                        .value("Une erreur interne s'est produite."));
    }
}

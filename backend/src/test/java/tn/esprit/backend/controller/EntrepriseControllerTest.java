package tn.esprit.backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.service.IEntrepriseService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class EntrepriseControllerTest {

    private static final String JSON = "{\"id\":1,\"nom\":\"Esprit\",\"adresse\":\"Tunis\"}";

    @Mock
    private IEntrepriseService entrepriseService;

    @InjectMocks
    private EntrepriseController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    private Entreprise entreprise() {
        return Entreprise.builder().id(1L).nom("Esprit").adresse("Tunis").build();
    }

    @Test
    void add_returnsSavedEntreprise() throws Exception {
        when(entrepriseService.addEntreprise(any(Entreprise.class))).thenReturn(entreprise());

        mockMvc.perform(post("/entreprise/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Esprit"));
    }

    @Test
    void update_returnsUpdatedEntreprise() throws Exception {
        when(entrepriseService.updateEntreprise(any(Entreprise.class))).thenReturn(entreprise());

        mockMvc.perform(put("/entreprise/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void delete_callsService() throws Exception {
        mockMvc.perform(delete("/entreprise/delete/1"))
                .andExpect(status().isOk());

        verify(entrepriseService).deleteEntreprise(1L);
    }

    @Test
    void getById_returnsEntreprise() throws Exception {
        when(entrepriseService.getEntrepriseById(1L)).thenReturn(entreprise());

        mockMvc.perform(get("/entreprise/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.adresse").value("Tunis"));
    }

    @Test
    void getAll_returnsList() throws Exception {
        when(entrepriseService.getAllEntreprises()).thenReturn(List.of(entreprise(), entreprise()));

        mockMvc.perform(get("/entreprise/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }
}

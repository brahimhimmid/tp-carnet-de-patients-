package ma.tp.patients.adapter.in.web;
import ma.tp.patients.application.port.in.CreerPatientUseCase;
import ma.tp.patients.application.port.in.ListerPatientsUseCase;
import ma.tp.patients.application.port.in.SupprimerPatientUseCase;
import ma.tp.patients.domain.Patient;
import ma.tp.patients.domain.PatientInvalideException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
/**
 * Test de l'adaptateur WEB seul : @WebMvcTest démarre uniquement la couche HTTP.
 * Les cas d'utilisation sont remplacés par des « mocks » Mockito dont on décide les réponses.
 */
@WebMvcTest(PatientController.class)
class PatientControllerTest {
    @Autowired
    private MockMvc mvc;
    @MockitoBean
    private CreerPatientUseCase creer;
    @MockitoBean
    private ListerPatientsUseCase lister;
    @MockitoBean
    private SupprimerPatientUseCase supprimer;
    @TestConfiguration
    static class Horloge {
        @Bean
        Clock clock() {
            return Clock.fixed(Instant.parse("2026-11-25T10:00:00Z"), ZoneOffset.UTC);
        }
    }
    @Test
    void listeLesPatientsEnJson() throws Exception {
        Patient sara = Patient.reconstituer(UUID.randomUUID(), "ALAOUI", "Sara", "0612345678", LocalDate.of(1990, 5, 14));
        when(lister.lister("")).thenReturn(List.of(sara));
        mvc.perform(get("/api/patients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nom").value("ALAOUI"))
                .andExpect(jsonPath("$[0].dateNaissance").value("1990-05-14"))
                .andExpect(jsonPath("$[0].age").value(36));
    }
    @Test
    void renvoie400QuandUnChampManque() throws Exception {
        mvc.perform(post("/api/patients").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Alaoui\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Tous les champs sont obligatoires."));
    }
    @Test
    void renvoie400AvecLeMessageMetier() throws Exception {
        when(creer.creer(any())).thenThrow(new PatientInvalideException("Le téléphone doit contenir 10 chiffres."));
        mvc.perform(post("/api/patients").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nom":"Alaoui","prenom":"Sara","telephone":"123","dateNaissance":"1990-05-14"}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Le téléphone doit contenir 10 chiffres."));
    }
}

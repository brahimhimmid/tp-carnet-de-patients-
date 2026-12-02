package ma.tp.patients.integration;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
/**
 * Test d'INTÉGRATION : toute l'application démarre (contrôleur → service → JPA → Flyway) sur un VRAI PostgreSQL,
 * lancé dans un conteneur Docker jetable par Testcontainers.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class PatientApiIntegrationTest {
    @Container
    @ServiceConnection   // Spring Boot utilise l'URL, l'utilisateur et le mot de passe de ce conteneur
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17.5");
    @Autowired
    private MockMvc mvc;
    @Test
    void parcoursCompletCreerListerDoublonSupprimer() throws Exception {
        String json = """
                {"nom":"Alaoui","prenom":"Sara","telephone":"0612345678","dateNaissance":"1990-05-14"}""";
        // 1. Création → 201
        String reponse = mvc.perform(post("/api/patients").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nom").value("ALAOUI"))
                .andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(reponse, "$.id");
        // 2. Recherche (requête Spring Data exécutée par PostgreSQL)
        mvc.perform(get("/api/patients").param("recherche", "ala"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        // 3. Même téléphone → 409
        mvc.perform(post("/api/patients").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isConflict());
        // 4. Suppression → 204, puis introuvable → 404
        mvc.perform(delete("/api/patients/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/patients/" + id)).andExpect(status().isNotFound());
    }
}


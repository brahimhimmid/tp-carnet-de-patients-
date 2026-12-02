package ma.tp.patients.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

/** Test UNITAIRE du domaine : pas de Spring, pas de base, il s'exécute en quelques millisecondes. */
class PatientTest {
    private static final LocalDate AUJOURDHUI = LocalDate.of(2026, 11, 25);
    @Test
    void creeUnPatientValideEtNormaliseLesDonnees() throws Exception {
        Patient patient = Patient.creer(" alaoui ", " Sara ", "06 12-34.56 78", LocalDate.of(1990, 5, 14), AUJOURDHUI);
        assertThat(patient.id()).isNotNull();
        assertThat(patient.nom()).isEqualTo("ALAOUI");
        assertThat(patient.prenom()).isEqualTo("Sara");
        assertThat(patient.telephone()).isEqualTo("0612345678");
        assertThat(patient.ageA(AUJOURDHUI)).isEqualTo(36);
    }
    @Test
    void refuseUnTelephoneQuiNEstPasMarocain() {
        assertThatThrownBy(() -> Patient.creer("Alaoui", "Sara", "0812345678", LocalDate.of(1990, 5, 14), AUJOURDHUI))
                .isInstanceOf(PatientInvalideException.class)
                .hasMessageContaining("05, 06 ou 07");
    }
    @Test
    void refuseUneDateDeNaissanceDansLeFutur() {
        assertThatThrownBy(() -> Patient.creer("Alaoui", "Sara", "0612345678", AUJOURDHUI.plusDays(1), AUJOURDHUI))
                .isInstanceOf(PatientInvalideException.class);
    }
    @Test
    void refuseUnNomVide() {
        assertThatThrownBy(() -> Patient.creer("  ", "Sara", "0612345678", LocalDate.of(1990, 5, 14), AUJOURDHUI))
                .isInstanceOf(PatientInvalideException.class)
                .hasMessage("Le nom est obligatoire.");
    }
}

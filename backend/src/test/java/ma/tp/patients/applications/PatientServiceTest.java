package ma.tp.patients.applications;
import ma.tp.patients.application.PatientRepositoryEnMemoire;
import ma.tp.patients.application.port.in.CreerPatientUseCase;
import ma.tp.patients.application.port.in.CreerPatientUseCase.CreerPatientCommande;
import ma.tp.patients.application.service.PatientService;
import ma.tp.patients.domain.Patient;
import ma.tp.patients.domain.PatientIntrouvableException;
import ma.tp.patients.domain.TelephoneDejaUtiliseException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
/** Test des cas d'utilisation avec le faux repository : toujours sans Spring ni base de données. */
class PatientServiceTest {
    private PatientService service;
    @BeforeEach
    void preparer() {
        Clock horlogeFixe = Clock.fixed(Instant.parse("2026-11-25T10:00:00Z"), ZoneOffset.UTC);
        service = new PatientService(new PatientRepositoryEnMemoire(), horlogeFixe);
    }
    @Test
    void creeEtRetrouveUnPatient() {
        Patient cree = service.creer(commande("Alaoui", "0612345678"));
        assertThat(service.trouver(cree.id()).nom()).isEqualTo("ALAOUI");
        assertThat(service.lister("")).hasSize(1);
    }
    @Test
    void refuseDeuxPatientsAvecLeMemeTelephone() {
        service.creer(commande("Alaoui", "0612345678"));
        assertThatThrownBy(() -> service.creer(commande("Bennani", "06 12 34 56 78")))
                .isInstanceOf(TelephoneDejaUtiliseException.class);
    }
    @Test
    void rechercheParNomTrieeAlphabetiquement() {
        service.creer(commande("Tazi", "0600000001"));
        service.creer(commande("Alaoui", "0600000002"));
        service.creer(commande("Bennani", "0600000003"));
        assertThat(service.lister("")).extracting(Patient::nom).containsExactly("ALAOUI", "BENNANI", "TAZI");
        assertThat(service.lister("ben")).extracting(Patient::nom).containsExactly("BENNANI");
    }
    @Test
    void supprimerUnPatientInconnuLeveUneErreur() {
        assertThatThrownBy(() -> service.supprimer(UUID.randomUUID()))
                .isInstanceOf(PatientIntrouvableException.class);
    }
    private static CreerPatientCommande commande(String nom, String telephone) {
        return new CreerPatientUseCase.CreerPatientCommande(nom, "Sara", telephone, LocalDate.of(1990, 5, 14));
    }
}

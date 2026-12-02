package ma.tp.patients.application.port.in;

import ma.tp.patients.domain.Patient;

import java.time.LocalDate;

public interface CreerPatientUseCase {
    Patient creer(CreerPatientCommande commande);
    /** Les données nécessaires, sans rien de technique (ni JSON, ni HTTP). */
    record CreerPatientCommande(String nom, String prenom, String telephone, LocalDate dateNaissance) {
    }
}

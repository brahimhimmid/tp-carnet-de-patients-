package ma.tp.patients.application.port.in;

import ma.tp.patients.domain.Patient;

import java.util.List;
import java.util.UUID;

/** Port d'ENTRÉE : consulter les patients. */
public interface ListerPatientsUseCase {
    /** Tous les patients, triés par nom puis prénom ; filtrés si « recherche » n'est pas vide. */
    List<Patient> lister(String recherche);
    /** Le patient, ou PatientIntrouvableException s'il n'existe pas. */
    Patient trouver(UUID id);
}
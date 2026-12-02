package ma.tp.patients.application.port.in;

import java.util.UUID;

/** Port d'ENTRÉE : supprimer un patient (PatientIntrouvableException s'il n'existe pas). */
public interface SupprimerPatientUseCase {
    void supprimer(UUID id);
}

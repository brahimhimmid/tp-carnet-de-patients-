package ma.tp.patients.domain;

import java.util.UUID;

/** Le patient demandé n'existe pas. */
public class PatientIntrouvableException extends RuntimeException {
    public PatientIntrouvableException(UUID id) {
        super("Aucun patient avec l'identifiant " + id);
    }
}

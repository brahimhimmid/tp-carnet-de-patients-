package ma.tp.patients.application.port.out;

import ma.tp.patients.domain.Patient;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Port de SORTIE : ce dont l'application a besoin pour stocker les patients.
 * C'est l'application qui définit ce contrat ; la base de données s'y adapte (inversion de dépendance).
 */
public interface PatientRepositoryPort {
    Patient enregistrer(Patient patient);
    Optional<Patient> trouverParId(UUID id);
    boolean telephoneExiste(String telephone);
    /** Recherche dans le nom ou le prénom (sans tenir compte des majuscules), triée par nom puis prénom. */
    List<Patient> rechercher(String recherche);
    void supprimer(UUID id);
}

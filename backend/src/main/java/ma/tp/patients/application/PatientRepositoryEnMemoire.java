package ma.tp.patients.application;

import ma.tp.patients.application.port.out.PatientRepositoryPort;
import ma.tp.patients.domain.Patient;

import java.util.*;

/**
 * Faux adaptateur de sortie, en mémoire. Possible UNIQUEMENT grâce au port : le service ne voit pas la différence
 * avec PostgreSQL. C'est le bénéfice concret de l'architecture hexagonale.
 */
public class PatientRepositoryEnMemoire implements PatientRepositoryPort {
    private final Map<UUID, Patient> patients = new LinkedHashMap<>();
    @Override
    public Patient enregistrer(Patient patient) {
        patients.put(patient.id(), patient);
        return patient;
    }
    @Override
    public Optional<Patient> trouverParId(UUID id) {
        return Optional.ofNullable(patients.get(id));
    }
    @Override
    public boolean telephoneExiste(String telephone) {
        return patients.values().stream().anyMatch(p -> p.telephone().equals(telephone));
    }
    @Override
    public List<Patient> rechercher(String recherche) {
        String r = recherche.toLowerCase();
        return patients.values().stream()
                .filter(p -> p.nom().toLowerCase().contains(r) || p.prenom().toLowerCase().contains(r))
                .sorted(Comparator.comparing(Patient::nom).thenComparing(Patient::prenom))
                .toList();
    }
    @Override
    public void supprimer(UUID id) {
        patients.remove(id);
    }
}

package ma.tp.patients.adapter.out.persistence;

import ma.tp.patients.application.port.out.PatientRepositoryPort;
import ma.tp.patients.domain.Patient;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Adaptateur de SORTIE : implémente le port avec Spring Data JPA et traduit Entity ⇄ domaine. */
@Component
class PatientPersistenceAdapter implements PatientRepositoryPort {
    private final PatientJpaRepository jpa;
    PatientPersistenceAdapter(PatientJpaRepository jpa) {
        this.jpa = jpa;
    }
    @Override
    public Patient enregistrer(Patient patient) {
        // TODO 4 : convertir en entity, jpa.save(...), reconvertir le résultat en domaine
        PatientEntity sauvegarde = jpa.save(versEntity(patient));
        return versDomaine(sauvegarde);
    }
    @Override
    public Optional<Patient> trouverParId(UUID id) {
        // TODO 5 : jpa.findById(...) renvoie un Optional<PatientEntity> : le convertir avec map(...)
        return jpa.findById(id).map(PatientPersistenceAdapter::versDomaine);
    }
    @Override
    public boolean telephoneExiste(String telephone) {
        // TODO 6
        return jpa.existsByTelephone(telephone);
    }
    @Override
    public List<Patient> rechercher(String recherche) {
        // TODO 7 : recherche vide → tous les patients triés ; sinon → la recherche du TODO 3.
        //          Convertir chaque entity en Patient (stream().map(...).toList())
        List<PatientEntity> entities;
        if (recherche == null || recherche.isBlank()) {
            entities = jpa.findAllByOrderByNomAscPrenomAsc();
        } else {
            String r = recherche.trim();
            entities = jpa.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrderByNomAscPrenomAsc(r, r);
        }
        return entities.stream().map(PatientPersistenceAdapter::versDomaine).toList();
    }
    @Override
    public void supprimer(UUID id) {
        // TODO 8
        jpa.deleteById(id);
    }
    private static PatientEntity versEntity(Patient p) {
        // TODO 9 : new PatientEntity(...) à partir des accesseurs du patient
        return new PatientEntity(p.id(), p.nom(), p.prenom(), p.telephone(), p.dateNaissance());
    }
    private static Patient versDomaine(PatientEntity e) {
        // TODO 10 : Patient.reconstituer(...) (et surtout pas Patient.creer : pourquoi ?)
        // Patient.creer génèrerait un NOUVEL id (on perdrait l'identité du patient en base) et revaliderait
        // des règles métier qui peuvent avoir changé depuis l'enregistrement : une donnée déjà en base doit
        // toujours pouvoir être relue. reconstituer garde l'id et ne refait pas de validation.
        return Patient.reconstituer(e.getId(), e.getNom(), e.getPrenom(), e.getTelephone(), e.getDateNaissance());
    }
}

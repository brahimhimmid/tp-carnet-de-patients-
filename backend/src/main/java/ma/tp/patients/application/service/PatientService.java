package ma.tp.patients.application.service;

import ma.tp.patients.application.port.in.CreerPatientUseCase;
import ma.tp.patients.application.port.in.ListerPatientsUseCase;
import ma.tp.patients.application.port.in.SupprimerPatientUseCase;
import ma.tp.patients.application.port.out.PatientRepositoryPort;
import ma.tp.patients.domain.Patient;
import ma.tp.patients.domain.PatientIntrouvableException;
import ma.tp.patients.domain.TelephoneDejaUtiliseException;

import java.time.Clock;
import java.time.LocalDate;
import java.util.*;

/**
 * Les cas d'utilisation : orchestrent le domaine et les ports de sortie.
 * Aucune annotation Spring : la classe est déclarée comme bean dans config/BeanConfiguration (étape 4).
 */
public class PatientService implements CreerPatientUseCase, ListerPatientsUseCase, SupprimerPatientUseCase {
    private final PatientRepositoryPort repository;
    private final Clock clock;
    public PatientService(PatientRepositoryPort repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }
    @Override
    public Patient creer(CreerPatientCommande commande) {
        // TODO 1 : créer le Patient avec Patient.creer(...) ; la date du jour vient de LocalDate.now(clock)
        Patient patient = Patient.creer(commande.nom(), commande.prenom(), commande.telephone(), commande.dateNaissance(), LocalDate.now(clock));
        // TODO 2 : si le téléphone (NETTOYÉ, celui du patient créé) existe déjà → TelephoneDejaUtiliseException
       if(repository.telephoneExiste(patient.telephone())){
           throw new TelephoneDejaUtiliseException(patient.telephone());
       }
        // TODO 3 : enregistrer le patient avec le repository et renvoyer le résultat

            return repository.enregistrer(patient);


    }
    @Override
    public List<Patient> lister(String recherche) {
        String filtre = recherche == null ? "" : recherche.trim();
        return repository.rechercher(filtre);
    }

    @Override
    public Patient trouver(UUID id) {
        return repository.trouverParId(id)
                .orElseThrow(() -> new PatientIntrouvableException(id));
    }


    @Override
    public void supprimer(UUID id) {
        trouver(id);                 // lance PatientIntrouvableException s'il n'existe pas
        repository.supprimer(id);
    }

}

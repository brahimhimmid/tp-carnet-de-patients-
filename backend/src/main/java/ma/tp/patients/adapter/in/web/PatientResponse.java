package ma.tp.patients.adapter.in.web;

import ma.tp.patients.domain.Patient;

import java.time.LocalDate;
import java.util.UUID;

/** Le JSON RENVOYÉ au frontend. */
public record PatientResponse(UUID id, String nom, String prenom, String telephone, LocalDate dateNaissance, int age) {
    static PatientResponse depuis(Patient patient, LocalDate aujourdhui) {
        return new PatientResponse(patient.id(), patient.nom(), patient.prenom(), patient.telephone(),
                patient.dateNaissance(), patient.ageA(aujourdhui));
    }
}

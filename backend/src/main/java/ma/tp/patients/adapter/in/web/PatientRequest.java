package ma.tp.patients.adapter.in.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** Le JSON REÇU pour créer un patient. Validation de FORME ici ; les règles métier sont dans le domaine. */
public record PatientRequest(
        @NotBlank @Size(max = 100) String nom,
        @NotBlank @Size(max = 100) String prenom,
        @NotBlank String telephone,
        @NotNull LocalDate dateNaissance) {
}

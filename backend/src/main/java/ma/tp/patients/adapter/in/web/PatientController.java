package ma.tp.patients.adapter.in.web;

import jakarta.validation.Valid;
import ma.tp.patients.application.port.in.CreerPatientUseCase;
import ma.tp.patients.application.port.in.CreerPatientUseCase.CreerPatientCommande;
import ma.tp.patients.application.port.in.ListerPatientsUseCase;
import ma.tp.patients.application.port.in.SupprimerPatientUseCase;
import ma.tp.patients.domain.Patient;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Adaptateur d'ENTRÉE : traduit HTTP/JSON en appels aux ports d'entrée (use cases).
 * Il ne connaît que les interfaces des cas d'utilisation, jamais le service concret ni la base.
 */
@RestController
@RequestMapping("/api/patients")
public class PatientController {
    private final CreerPatientUseCase creerPatient;
    private final ListerPatientsUseCase listerPatients;
    private final SupprimerPatientUseCase supprimerPatient;
    private final Clock clock;

    public PatientController(CreerPatientUseCase creerPatient, ListerPatientsUseCase listerPatients,
                             SupprimerPatientUseCase supprimerPatient, Clock clock) {
        this.creerPatient = creerPatient;
        this.listerPatients = listerPatients;
        this.supprimerPatient = supprimerPatient;
        this.clock = clock;
    }

    /** GET /api/patients?recherche=... → liste triée par nom puis prénom, filtrée si « recherche » est fourni. */
    @GetMapping
    public List<PatientResponse> lister(@RequestParam(defaultValue = "") String recherche) {
        LocalDate aujourdhui = LocalDate.now(clock);
        return listerPatients.lister(recherche).stream()
                .map(p -> PatientResponse.depuis(p, aujourdhui))
                .toList();
    }

    /** GET /api/patients/{id} → 200, ou 404 si le patient n'existe pas. */
    @GetMapping("/{id}")
    public PatientResponse trouver(@PathVariable UUID id) {
        return PatientResponse.depuis(listerPatients.trouver(id), LocalDate.now(clock));
    }

    /** POST /api/patients → 201 Created avec l'en-tête Location et le patient créé. */
    @PostMapping
    public ResponseEntity<PatientResponse> creer(@Valid @RequestBody PatientRequest request) {
        Patient patient = creerPatient.creer(new CreerPatientCommande(
                request.nom(), request.prenom(), request.telephone(), request.dateNaissance()));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(patient.id()).toUri();
        return ResponseEntity.created(location).body(PatientResponse.depuis(patient, LocalDate.now(clock)));
    }

    /** DELETE /api/patients/{id} → 204 No Content, ou 404 si le patient n'existe pas. */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable UUID id) {
        supprimerPatient.supprimer(id);
    }
}

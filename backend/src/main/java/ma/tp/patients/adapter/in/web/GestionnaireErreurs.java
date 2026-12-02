package ma.tp.patients.adapter.in.web;

import ma.tp.patients.domain.PatientIntrouvableException;
import ma.tp.patients.domain.PatientInvalideException;
import ma.tp.patients.domain.TelephoneDejaUtiliseException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Gestion CENTRALISÉE des erreurs de l'adaptateur web.
 * Traduit les exceptions (domaine et HTTP) en réponses JSON au format ProblemDetail (RFC 9457).
 */
@RestControllerAdvice
public class GestionnaireErreurs {

    // --- Exceptions du domaine ---

    /** Patient inexistant → 404 Not Found. */
    @ExceptionHandler(PatientIntrouvableException.class)
    ProblemDetail introuvable(PatientIntrouvableException e) {
        return probleme(HttpStatus.NOT_FOUND, "Patient introuvable", e.getMessage());
    }

    /** Règle métier violée (téléphone, date de naissance…) → 400 Bad Request. */
    @ExceptionHandler(PatientInvalideException.class)
    ProblemDetail invalide(PatientInvalideException e) {
        return probleme(HttpStatus.BAD_REQUEST, "Patient invalide", e.getMessage());
    }

    /** Téléphone déjà attribué à un autre patient → 409 Conflict. */
    @ExceptionHandler(TelephoneDejaUtiliseException.class)
    ProblemDetail telephoneDejaUtilise(TelephoneDejaUtiliseException e) {
        return probleme(HttpStatus.CONFLICT, "Téléphone déjà utilisé", e.getMessage());
    }

    // --- Erreurs de forme de la requête HTTP ---

    /** Champ manquant ou vide (@Valid sur le corps) → 400 Bad Request. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail champsManquants(MethodArgumentNotValidException e) {
        return probleme(HttpStatus.BAD_REQUEST, "Requête invalide", "Tous les champs sont obligatoires.");
    }

    /** JSON mal formé ou date illisible → 400 Bad Request. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    ProblemDetail jsonIllisible(HttpMessageNotReadableException e) {
        return probleme(HttpStatus.BAD_REQUEST, "Requête invalide",
                "Le corps de la requête est illisible (JSON ou format de date incorrect).");
    }

    /** Paramètre d'URL du mauvais type (ex. id qui n'est pas un UUID) → 400 Bad Request. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ProblemDetail mauvaisParametre(MethodArgumentTypeMismatchException e) {
        return probleme(HttpStatus.BAD_REQUEST, "Requête invalide",
                "Le paramètre « " + e.getName() + " » a une valeur incorrecte.");
    }

    private static ProblemDetail probleme(HttpStatus statut, String titre, String detail) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(statut, detail);
        pd.setTitle(titre);
        return pd;
    }
}

package ma.tp.patients.domain;

import java.time.LocalDate;
import java.time.Period;
import java.util.Objects;
import java.util.UUID;

public final class Patient {
    /** 10 chiffres commençant par 05, 06 ou 07. */
    private static final String TELEPHONE_MAROC = "0[5-7]\\d{8}";
    private final UUID id;
    private final String nom;
    private final String prenom;
    private final String telephone;
    private final LocalDate dateNaissance;
    private Patient(UUID id, String nom, String prenom, String telephone, LocalDate dateNaissance) {
        this.id = Objects.requireNonNull(id);
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
        this.dateNaissance = dateNaissance;
    }
    /** Création d'un NOUVEAU patient : les règles métier sont vérifiées ici, et nulle part ailleurs. */
    public static Patient creer(String nom, String prenom, String telephone, LocalDate dateNaissance,
                                LocalDate aujourdhui) {
        if (nom == null || nom.isBlank()){
            throw new PatientInvalideException("Le nom est obligatoire.");
        }
        if(prenom == null || prenom.isBlank()){
            throw new PatientInvalideException("Le prenom est obligatoire.");
        }
        // TODO 3 : retirer du téléphone les espaces, points et tirets, puis vérifier qu'il respecte TELEPHONE_MAROC,
        //          sinon → "Le téléphone doit contenir 10 chiffres et commencer par 05, 06 ou 07."
        String telephoneNettoye = telephone == null ? "" : telephone.replaceAll("[\\s.-]", "");
        if (!telephoneNettoye.matches(TELEPHONE_MAROC)) {
            throw new PatientInvalideException("Le téléphone doit contenir 10 chiffres et commencer par 05, 06 ou 07.");
        }
        // TODO 4 : date de naissance null ou après « aujourdhui »
        //          → "La date de naissance ne peut pas être dans le futur."
        if (dateNaissance == null || dateNaissance.isAfter(aujourdhui)) {
            throw new PatientInvalideException("La date de naissance ne peut pas être dans le futur.");
        }
        // TODO 5 : créer le patient avec un nouvel identifiant (UUID.randomUUID()),
        //          le nom sans espaces autour et EN MAJUSCULES, le prénom sans espaces autour, le téléphone nettoyé
        return new Patient(UUID.randomUUID(), nom.trim().toUpperCase(), prenom.trim(), telephoneNettoye, dateNaissance);
    }
    /** Reconstitution d'un patient DÉJÀ enregistré (lu depuis la base) : pas de nouvelle validation. */
    public static Patient reconstituer(UUID id, String nom, String prenom, String telephone, LocalDate dateNaissance) {
        return new Patient(id, nom, prenom, telephone, dateNaissance);
    }
    /** Une règle métier calculée : l'âge (en années révolues) à une date donnée. */
    public int ageA(LocalDate date) {
        // TODO 6 : utiliser Period.between(...) entre la date de naissance et « date »
        return Period.between(dateNaissance(),date).getYears();
    }
    public UUID id() { return id; }
    public String nom() { return nom; }
    public String prenom() { return prenom; }
    public String telephone() { return telephone; }
    public LocalDate dateNaissance() { return dateNaissance; }
}

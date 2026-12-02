package ma.tp.patients.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.UUID;

/** La forme d'un patient DANS LA BASE (table patient). Ce n'est pas le domaine : c'est un détail technique. */
@Entity
@Table(name = "patient")
public class PatientEntity {
    @Id
    private UUID id;
    @Column(nullable = false, length = 100)
    private String nom;
    @Column(nullable = false, length = 100)
    private String prenom;
    @Column(nullable = false, length = 10, unique = true)
    private String telephone;
    @Column(name = "date_naissance", nullable = false)
    private LocalDate dateNaissance;
    protected PatientEntity() {
        // exigé par JPA
    }
    public PatientEntity(UUID id, String nom, String prenom, String telephone, LocalDate dateNaissance) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
        this.dateNaissance = dateNaissance;
    }
    public UUID getId() { return id; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getTelephone() { return telephone; }
    public LocalDate getDateNaissance() { return dateNaissance; }
}

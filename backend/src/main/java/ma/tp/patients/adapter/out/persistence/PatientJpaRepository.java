package ma.tp.patients.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Spring Data écrit l'implémentation (et le SQL) à partir du NOM des méthodes.
 * JpaRepository fournit déjà : save, findById, deleteById, findAll...
 */
interface PatientJpaRepository extends JpaRepository<PatientEntity, UUID> {
    boolean existsByTelephone(String telephone);
    // TODO 2 : une méthode qui renvoie TOUS les patients triés par nom puis prénom

    List<PatientEntity> findAllByOrderByNomAscPrenomAsc();

    // TODO 3 : une méthode qui renvoie les patients dont le nom OU le prénom CONTIENT le texte,

    List<PatientEntity> findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrderByNomAscPrenomAsc(String nom, String prenom);

    //          sans tenir compte des majuscules, triés par nom puis prénom (elle prend 2 paramètres)
}

package ca.collegeuniversel.evenuc_api.repository;

import ca.collegeuniversel.evenuc_api.entity.Inscription;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InscriptionRepository extends JpaRepository<Inscription, Integer> {

    boolean existsByEtudiantIdAndEvenementId(Integer etudiantId, Integer evenementId);

    boolean existsByEvenementId(Integer evenementId);

    long countByEvenementIdAndStatutIn(Integer evenementId, List<String> statuts);

    List<Inscription> findByEtudiantIdOrderByDateDemandeDesc(Integer etudiantId);

    List<Inscription> findByEvenementIdOrderByDateDemandeAsc(Integer evenementId);
}
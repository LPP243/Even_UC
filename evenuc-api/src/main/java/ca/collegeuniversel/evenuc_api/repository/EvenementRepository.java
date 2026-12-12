package ca.collegeuniversel.evenuc_api.repository;

import ca.collegeuniversel.evenuc_api.entity.Evenement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface EvenementRepository extends JpaRepository<Evenement, Integer> {

    @Query("""
    SELECT e FROM Evenement e
    WHERE e.statut = 'PUBLIE'
      AND e.dateDebut > :maintenant
      AND (:categorieId IS NULL OR e.categorie.id = :categorieId)
     AND (:recherche = '' OR LOWER(e.titre) LIKE CONCAT('%', :recherche, '%')
                         OR LOWER(e.description) LIKE CONCAT('%', :recherche, '%'))
    ORDER BY e.dateDebut ASC
    """)
    List<Evenement> findPublicEvenements(
            @Param("maintenant") LocalDateTime maintenant,
            @Param("categorieId") Integer categorieId,
            @Param("recherche") String recherche
    );

    List<Evenement> findByOrganisateurIdOrderByDateDebutDesc(Integer organisateurId);
}
package ca.collegeuniversel.evenuc_api.repository;

import ca.collegeuniversel.evenuc_api.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Integer> {
    Optional<Utilisateur> findByCourriel(String courriel);
    boolean existsByCourriel(String courriel);
}
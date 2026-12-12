package ca.collegeuniversel.evenuc_api.repository;

import ca.collegeuniversel.evenuc_api.entity.Categorie;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategorieRepository extends JpaRepository<Categorie, Integer> {
}
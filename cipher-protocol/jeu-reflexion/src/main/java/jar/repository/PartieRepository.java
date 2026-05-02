package jar.repository;

import jar.model.Partie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PartieRepository extends JpaRepository<Partie, Long> {
    List<Partie> findByNomJoueurAndTermineeFalse(String nomJoueur);
    List<Partie> findByTermineeTrue();
}

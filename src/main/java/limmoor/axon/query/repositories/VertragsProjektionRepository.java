package limmoor.axon.query.repositories;

import limmoor.axon.query.projections.VertragsProjektion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA Repository für Vertrags-Projektionen.
 * <p>
 * SPRING DATA JPA:
 * ===============
 * - JpaRepository: Standard CRUD + Pagination/Sorting
 * - Query Methods: findByKundenId → automatische Query-Generierung
 */
@Repository
public interface VertragsProjektionRepository extends JpaRepository<VertragsProjektion, String> {

    List<VertragsProjektion> findByKundenId(String kundenId);
}

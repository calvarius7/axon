package limmoor.axon.query.repositories;

import limmoor.axon.query.projections.KundenProjektion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA Repository für Kunden-Projektionen.
 * <p>
 * CQRS READ MODEL:
 * Dieses Repository wird nur für Lese-Operationen verwendet.
 * Schreiboperationen erfolgen ausschließlich über Event Handlers.
 */
@Repository
public interface KundenProjektionRepository extends JpaRepository<KundenProjektion, String> {
}

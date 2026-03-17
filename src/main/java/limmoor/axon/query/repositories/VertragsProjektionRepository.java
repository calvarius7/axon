package limmoor.axon.query.repositories;

import limmoor.axon.query.projections.VertragsProjektion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA Repository für Vertrags-Projektionen.
 *
 * SPRING DATA JPA:
 * ===============
 * - JpaRepository: Standard CRUD + Pagination/Sorting
 * - Query Methods: findByKundenId → automatische Query-Generierung
 *
 * Für CQRS Read Models perfekt geeignet!
 */
@Repository
public interface VertragsProjektionRepository extends JpaRepository<VertragsProjektion, String> {

    /**
     * Findet alle Verträge eines bestimmten Kunden.
     * Spring Data generiert automatisch die Query aus dem Methodennamen.
     *
     * SPRING DATA QUERY METHOD:
     * findBy + Feldname = SELECT * FROM ... WHERE kundenId = ?
     */
    List<VertragsProjektion> findByKundenId(String kundenId);
}

package limmoor.axon.query.queryhandlers;

import limmoor.axon.query.projections.VertraegePage;
import limmoor.axon.query.projections.VertragsProjektion;
import limmoor.axon.query.queries.FindeAlleVertraegePaginiertQuery;
import limmoor.axon.query.queries.FindeVertragQuery;
import limmoor.axon.query.queries.FindeVertraegeVonKundeQuery;
import limmoor.axon.query.repositories.VertragsProjektionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Query Handler für Vertrags-Abfragen.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class VertragsQueryHandler {

    private final VertragsProjektionRepository repository;

    @QueryHandler
    public Optional<VertragsProjektion> handle(final FindeVertragQuery query) {
        log.info("Query Handler: Verarbeite FindeVertragQuery für Vertrag {}", query.vertragsId().wert());
        return repository.findById(query.vertragsId().wert());
    }

    /**
     * Query Handler mit Repository-Filterung.
     * Demonstriert komplexere Queries im Read Model.
     */
    @QueryHandler
    public List<VertragsProjektion> handle(final FindeVertraegeVonKundeQuery query) {
        log.info("Query Handler: Verarbeite FindeVertraegeVonKundeQuery für Kunde {}", query.kundenId().wert());
        return repository.findByKundenId(query.kundenId().wert());
    }

    /**
     * EINFACHES BEISPIEL: Query Handler mit NUR Pagination.
     * <p>
     * HIER SIEHT MAN DEN WERT VON QUERY-OBJEKTEN (Simple Version)!
     * =============================================================
     * <p>
     * Diese Query hat nur 2 Parameter (page, size), aber trotzdem
     * nutzen wir ein Query-Objekt. Warum?
     * <p>
     * 1. SELBST-DOKUMENTIEREND:
     *    new FindeAlleVertraegePaginiertQuery(0, 20)
     *    → Klar was gemeint ist!
     * <p>
     * 2. VALIDIERUNG:
     *    Das Query-Objekt validiert (page >= 0, size zwischen 1-100)
     * <p>
     * 3. ERWEITERBAR:
     *    Morgen Sortierung? Einfach Query erweitern!
     *    Dieser Handler muss nicht geändert werden.
     */
    @QueryHandler
    public VertraegePage handle(final FindeAlleVertraegePaginiertQuery query) {
        log.info("Query Handler: Verarbeite FindeAlleVertraegePaginiertQuery - Page: {}, Size: {}",
            query.page(), query.size());

        // Einfache Pagination ohne Filter
        final Pageable pageable = PageRequest.of(
            query.page(),
            query.size(),
            Sort.by("aktivierungsdatum").descending()  // Default: Nach Aktivierung sortiert
        );

        // Query ausführen
        final Page<VertragsProjektion> page = repository.findAll(pageable);

        // Response konvertieren
        final VertraegePage result = new VertraegePage(
            page.getContent(),
            page.getNumber(),
            page.getSize(),
            page.getTotalElements(),
            page.getTotalPages()
        );

        log.info("Query Result: {} Verträge gefunden, Seite {}/{}",
            result.gesamtAnzahl(), result.aktuelleSeite() + 1, result.gesamtSeiten());

        return result;
    }
}

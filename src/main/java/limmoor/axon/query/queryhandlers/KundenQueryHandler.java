package limmoor.axon.query.queryhandlers;

import limmoor.axon.query.projections.KundenProjektion;
import limmoor.axon.query.queries.FindeAlleKundenQuery;
import limmoor.axon.query.queries.FindeKundeQuery;
import limmoor.axon.query.repositories.KundenProjektionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Query Handler für Kunden-Abfragen.
 * <p>
 * AXON QUERY HANDLERS:
 * Query Handlers verarbeiten Queries und liefern Daten aus dem Read Model zurück.
 * {@code @QueryHandler} markiert Methoden, die auf Queries reagieren.
 * Axon routet Queries automatisch an den passenden Handler basierend
 * auf dem Query-Typ und optionalen Namen.
 * <p>
 * CQRS:
 * Diese Handler greifen NUR auf das Read Model (Projektionen) zu,
 * NIEMALS auf Aggregates. Aggregates sind für Commands reserviert.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class KundenQueryHandler {

    private final KundenProjektionRepository repository;

    /**
     * AXON QUERY HANDLER:
     * Verarbeitet FindeKundeQuery und gibt die Kunden-Projektion zurück.
     * <p>
     * Axon verwendet den Parameter-Typ (FindeKundeQuery) für das Routing.
     */
    @QueryHandler
    public Optional<KundenProjektion> handle(final FindeKundeQuery query) {
        log.info("Query Handler: Verarbeite FindeKundeQuery für Kunde {}", query.kundenId().wert());
        return repository.findById(query.kundenId().wert());
    }

    /**
     * Query Handler für alle Kunden.
     */
    @QueryHandler
    public List<KundenProjektion> handle(final FindeAlleKundenQuery query) {
        log.info("Query Handler: Verarbeite FindeAlleKundenQuery");
        return repository.findAll();
    }
}

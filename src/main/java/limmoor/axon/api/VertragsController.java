package limmoor.axon.api;

import limmoor.axon.api.dto.VertragBeantragenRequest;
import limmoor.axon.api.dto.VertragKuendigenRequest;
import limmoor.axon.api.dto.VertragsDto;
import limmoor.axon.application.VertragsVerwaltungsService;
import limmoor.axon.domain.valueobjects.KundenId;
import limmoor.axon.domain.valueobjects.Produkttyp;
import limmoor.axon.domain.valueobjects.VertragsId;
import limmoor.axon.query.projections.VertraegePage;
import limmoor.axon.query.projections.VertragsProjektion;
import limmoor.axon.query.queries.FindeAlleVertraegePaginiertQuery;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * REST Controller für Vertrags-Operationen.
 */
@RestController
@RequestMapping("/api/vertraege")
@RequiredArgsConstructor
@Slf4j
public class VertragsController {

    private final VertragsVerwaltungsService vertragsService;
    private final QueryGateway queryGateway;

    /**
     * POST /api/vertraege - Vertrag beantragen (Command).
     *
     * Dieser Endpoint startet den kompletten Saga-Workflow:
     * Beantragung → Prüfung → Aktivierung
     */
    @PostMapping
    public CompletableFuture<ResponseEntity<VertragsDto>> vertragBeantragen(
        @RequestBody final VertragBeantragenRequest request
    ) {
        log.info("REST API: Vertrag beantragen für Kunde {} mit Produkt {}",
                request.kundenId(), request.produkttyp());

        return vertragsService.vertragBeantragen(
                KundenId.von(request.kundenId()),
                        request.produkttyp()
            )
            .thenApply(vertragsId -> {
                final VertragsDto dto = new VertragsDto(
                    vertragsId.wert(),
                        request.kundenId(),
                        request.produkttyp()
                );
                return ResponseEntity.status(HttpStatus.CREATED).body(dto);
            })
            .exceptionally(ex -> {
                log.error("Fehler beim Beantragen des Vertrags", ex);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
            });
    }

    /**
     * DELETE /api/vertraege/{id} - Vertrag kündigen (Command).
     */
    @DeleteMapping("/{id}")
    public CompletableFuture<ResponseEntity<Void>> vertragKuendigen(
        @PathVariable final String id,
        @RequestBody(required = false) final VertragKuendigenRequest request
    ) {
        log.info("REST API: Vertrag kündigen {}", id);

        final String grund = request != null ? request.grund() : "Kundenwunsch";

        return vertragsService.vertragKuendigen(VertragsId.von(id), grund)
            .thenApply(result -> ResponseEntity.ok().<Void>build())
            .exceptionally(ex -> {
                log.error("Fehler beim Kündigen des Vertrags", ex);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
            });
    }

    /**
     * GET /api/vertraege/{id} - Vertrag abfragen (Query).
     */
    @GetMapping("/{id}")
    public CompletableFuture<ResponseEntity<VertragsProjektion>> findeVertrag(
        @PathVariable final String id
    ) {
        log.info("REST API: Finde Vertrag {}", id);

        return vertragsService.findeVertrag(VertragsId.von(id))
            .thenApply(optional -> optional
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build())
            );
    }

    /**
     * GET /api/kunden/{kundenId}/vertraege - Verträge eines Kunden (Query).
     */
    @GetMapping("/kunde/{kundenId}")
    public CompletableFuture<ResponseEntity<List<VertragsProjektion>>> findeVertraegeVonKunde(
        @PathVariable final String kundenId
    ) {
        log.info("REST API: Finde Verträge für Kunde {}", kundenId);

        return vertragsService.findeVertraegeVonKunde(KundenId.von(kundenId))
            .thenApply(ResponseEntity::ok);
    }

    /**
     * GET /api/vertraege/alle - EINFACHES BEISPIEL: Nur Pagination!
     *
     * WARUM QUERY-OBJEKTE? Simple Version! 🎯
     * =======================================
     *
     * Nur 2 Parameter (page, size) - trotzdem Query-Objekt!
     *
     * BEISPIEL-AUFRUFE:
     * ----------------
     * GET /api/vertraege/alle?page=0&size=20      # Erste Seite, 20 Einträge
     * GET /api/vertraege/alle?page=1&size=10      # Zweite Seite, 10 Einträge
     * GET /api/vertraege/alle                     # Default: Seite 0, 20 Einträge
     *
     * VORTEIL:
     * -------
     * Query-Objekt kapselt Parameter + Validierung
     * Morgen Sortierung? Einfach Query erweitern, Handler bleibt gleich!
     */
    @GetMapping("/alle")
    public CompletableFuture<ResponseEntity<VertraegePage>> findeAlleVertraege(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        log.info("REST API: Finde alle Verträge - Page: {}, Size: {}", page, size);

        // Query-Objekt erstellen (nur 2 Parameter!)
        FindeAlleVertraegePaginiertQuery query = new FindeAlleVertraegePaginiertQuery(page, size);

        // Über QueryGateway senden
        return queryGateway.query(
                query,
                ResponseTypes.instanceOf(VertraegePage.class)
            )
            .thenApply(ResponseEntity::ok)
            .exceptionally(ex -> {
                log.error("Fehler beim Laden der Verträge", ex);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(VertraegePage.leer());
            });
    }
}

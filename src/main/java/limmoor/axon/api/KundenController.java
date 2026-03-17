package limmoor.axon.api;

import limmoor.axon.api.dto.AdresseRequest;
import limmoor.axon.api.dto.KundeAnlegenRequest;
import limmoor.axon.api.dto.KundenDto;
import limmoor.axon.application.KundenVerwaltungsService;
import limmoor.axon.domain.valueobjects.Adresse;
import limmoor.axon.domain.valueobjects.KundenId;
import limmoor.axon.query.projections.KundenProjektion;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * REST Controller für Kunden-Operationen.
 *
 * Diese Schicht ist die Schnittstelle zur Außenwelt (Presentation Layer).
 * Sie delegiert alle Operationen an Application Services.
 */
@RestController
@RequestMapping("/api/kunden")
@RequiredArgsConstructor
@Slf4j
public class KundenController {

    private final KundenVerwaltungsService kundenService;

    /**
     * POST /api/kunden - Neuen Kunden anlegen (Command).
     */
    @PostMapping
    public CompletableFuture<ResponseEntity<KundenDto>> kundeAnlegen(
        @RequestBody final KundeAnlegenRequest request
    ) {
        log.info("REST API: Anlegen eines neuen Kunden: {} {}", request.vorname(), request.nachname());

        final Adresse adresse = new Adresse(
                request.strasse(),
                request.hausnummer(),
                request.postleitzahl(),
                request.ort()
        );

        return kundenService.kundeAnlegen(
                        request.vorname(),
                        request.nachname(),
                        request.email(),
                adresse
            )
            .thenApply(kundenId -> {
                final KundenDto dto = new KundenDto(
                    kundenId.wert(),
                        request.vorname(),
                        request.nachname(),
                        request.email()
                );
                return ResponseEntity.status(HttpStatus.CREATED).body(dto);
            })
            .exceptionally(ex -> {
                log.error("Fehler beim Anlegen des Kunden", ex);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
            });
    }

    /**
     * PUT /api/kunden/{id}/adresse - Adresse ändern (Command).
     */
    @PutMapping("/{id}/adresse")
    public CompletableFuture<ResponseEntity<Void>> adresseAendern(
        @PathVariable final String id,
        @RequestBody final AdresseRequest request
    ) {
        log.info("REST API: Adresse ändern für Kunde {}", id);

        final Adresse neueAdresse = new Adresse(
                request.strasse(),
                request.hausnummer(),
                request.postleitzahl(),
                request.ort()
        );

        return kundenService.adresseAendern(KundenId.von(id), neueAdresse)
            .thenApply(_ -> ResponseEntity.ok().<Void>build())
            .exceptionally(ex -> {
                log.error("Fehler beim Ändern der Adresse", ex);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
            });
    }

    /**
     * GET /api/kunden/{id} - Kunde abfragen (Query).
     */
    @GetMapping("/{id}")
    public CompletableFuture<ResponseEntity<KundenProjektion>> findeKunde(@PathVariable final String id) {
        log.info("REST API: Finde Kunde {}", id);

        return kundenService.findeKunde(KundenId.von(id))
            .thenApply(optional -> optional
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build())
            );
    }

    /**
     * GET /api/kunden - Alle Kunden abfragen (Query).
     */
    @GetMapping
    public CompletableFuture<ResponseEntity<List<KundenProjektion>>> findeAlleKunden() {
        log.info("REST API: Finde alle Kunden");

        return kundenService.findeAlleKunden()
            .thenApply(ResponseEntity::ok);
    }


}

package limmoor.axon.query.eventhandlers;

import limmoor.axon.domain.events.KundeAdresseGeaendertEvent;
import limmoor.axon.domain.events.KundeAngelegtEvent;
import limmoor.axon.query.projections.AdresseProjektion;
import limmoor.axon.query.projections.KundenProjektion;
import limmoor.axon.query.repositories.KundenProjektionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

/**
 * Event Handler für Kunden-Projektionen.
 * <p>
 * AXON EVENT HANDLERS:
 * Event Handlers reagieren auf Events und aktualisieren das Read Model.
 * Sie sind das Bindeglied zwischen Write Model (Events) und Read Model (Projektionen).
 * <p>
 * WICHTIG:
 * - @EventHandler Methoden werden asynchron aufgerufen (Standard)
 * - Sie sollten idempotent sein (mehrfaches Ausführen = gleiches Ergebnis)
 * - Fehler hier beeinflussen NICHT das Write Model
 * - Event Handlers können auf mehrere Event-Typen reagieren
 * <p>
 * PROCESSING GROUPS:
 * Event Handler können in Processing Groups organisiert werden für:
 * - Parallele Verarbeitung
 * - Separate Fehlerbehandlung
 * - Replay von Events
 * Hier könnte @ProcessingGroup("kunden-projektionen") verwendet werden.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class KundenProjektionEventHandler {

    private final KundenProjektionRepository repository;

    /**
     * AXON EVENT HANDLER:
     * Wird aufgerufen wenn ein KundeAngelegtEvent publiziert wird.
     * <p>
     * Hier aktualisieren wir das Read Model (Projektion) in der Datenbank.
     */
    @EventHandler
    public void on(final KundeAngelegtEvent event) {
        log.info("Event Handler: Verarbeite KundeAngelegtEvent für Kunde {}", event.kundenId().wert());

        // Read Model aktualisieren
        final var projektion = new KundenProjektion(
            event.kundenId().wert(),
            event.vorname(),
            event.nachname(),
            event.email(),
            new AdresseProjektion(
                event.adresse().strasse(),
                event.adresse().hausnummer(),
                event.adresse().postleitzahl(),
                event.adresse().ort()
            )
        );

        repository.save(projektion);
        log.info("Kunden-Projektion gespeichert für Kunde {}", event.kundenId().wert());
    }

    /**
     * Event Handler für Adressänderungen.
     */
    @EventHandler
    public void on(final KundeAdresseGeaendertEvent event) {
        log.info("Event Handler: Verarbeite KundeAdresseGeaendertEvent für Kunde {}", event.kundenId().wert());

        // Existierende Projektion laden und aktualisieren
        repository.findById(event.kundenId().wert())
            .ifPresent(projektion -> {
                projektion.setAdresse(new AdresseProjektion(
                    event.neueAdresse().strasse(),
                    event.neueAdresse().hausnummer(),
                    event.neueAdresse().postleitzahl(),
                    event.neueAdresse().ort()
                ));
                repository.save(projektion);
                log.info("Adresse aktualisiert für Kunde {}", event.kundenId().wert());
            });
    }
}

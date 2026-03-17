package limmoor.axon.query.eventhandlers;

import limmoor.axon.domain.events.*;
import limmoor.axon.domain.valueobjects.Vertragsstatus;
import limmoor.axon.query.projections.KundenProjektion;
import limmoor.axon.query.projections.VertragsProjektion;
import limmoor.axon.query.repositories.KundenProjektionRepository;
import limmoor.axon.query.repositories.VertragsProjektionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

/**
 * Event Handler für Vertrags-Projektionen.
 * <p>
 * Demonstriert komplexere Projektions-Logik mit denormalisierten Daten.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class VertragsProjektionEventHandler {

    private final VertragsProjektionRepository vertragsRepository;
    private final KundenProjektionRepository kundenRepository;

    /**
     * Event Handler für neue Verträge.
     * <p>
     * DENORMALISIERUNG:
     * Wir holen Kunden-Informationen und speichern sie direkt in der
     * Vertrags-Projektion, um spätere Joins zu vermeiden (CQRS Pattern).
     */
    @EventHandler
    public void on(final VertragBeantragtEvent event) {
        log.info("Event Handler: Verarbeite VertragBeantragtEvent für Vertrag {}", event.vertragsId().wert());

        // Kunden-Daten für Denormalisierung laden
        final String kundenName = kundenRepository.findById(event.kundenId().wert())
            .map(k -> k.getVorname() + " " + k.getNachname())
            .orElse("Unbekannt");

        final var projektion = new VertragsProjektion(
            event.vertragsId().wert(),
            event.kundenId().wert(),
            kundenName,
            event.produkttyp(),
            Vertragsstatus.BEANTRAGT,
            event.geschwindigkeit().downloadMbits(),
            event.geschwindigkeit().uploadMbits(),
            event.monatlicheGebuehr().betrag(),
            event.monatlicheGebuehr().waehrung().getCurrencyCode(),
            null,
            null,
            null
        );

        vertragsRepository.save(projektion);
        log.info("Vertrags-Projektion erstellt für Vertrag {}", event.vertragsId().wert());
    }

    @EventHandler
    public void on(final VertragGeprueftEvent event) {
        log.info("Event Handler: Verarbeite VertragGeprueftEvent für Vertrag {}", event.vertragsId().wert());

        vertragsRepository.findById(event.vertragsId().wert())
            .ifPresent(projektion -> {
                projektion.setStatus(Vertragsstatus.GEPRUEFT);
                vertragsRepository.save(projektion);
            });
    }

    @EventHandler
    public void on(final VertragAbgelehntEvent event) {
        log.info("Event Handler: Verarbeite VertragAbgelehntEvent für Vertrag {}", event.vertragsId().wert());

        vertragsRepository.findById(event.vertragsId().wert())
            .ifPresent(projektion -> {
                projektion.setStatus(Vertragsstatus.GEKUENDIGT);
                projektion.setKuendigungsgrund(event.ablehnungsgrund());
                vertragsRepository.save(projektion);
            });
    }

    @EventHandler
    public void on(final VertragAktiviertEvent event) {
        log.info("Event Handler: Verarbeite VertragAktiviertEvent für Vertrag {}", event.vertragsId().wert());

        vertragsRepository.findById(event.vertragsId().wert())
            .ifPresent(projektion -> {
                projektion.setStatus(Vertragsstatus.AKTIVIERT);
                projektion.setAktivierungsdatum(event.aktivierungsdatum());
                vertragsRepository.save(projektion);
            });
    }

    @EventHandler
    public void on(final VertragGekuendigtEvent event) {
        log.info("Event Handler: Verarbeite VertragGekuendigtEvent für Vertrag {}", event.vertragsId().wert());

        vertragsRepository.findById(event.vertragsId().wert())
            .ifPresent(projektion -> {
                projektion.setStatus(Vertragsstatus.GEKUENDIGT);
                projektion.setKuendigungsdatum(event.kuendigungsdatum());
                projektion.setKuendigungsgrund(event.kuendigungsgrund());
                vertragsRepository.save(projektion);
            });
    }
}

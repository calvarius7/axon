package limmoor.axon.sagas;

import limmoor.axon.domain.commands.VertragAktivierenCommand;
import limmoor.axon.domain.commands.VertragPruefenCommand;
import limmoor.axon.domain.events.*;
import limmoor.axon.domain.valueobjects.VertragsId;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.modelling.saga.EndSaga;
import org.axonframework.modelling.saga.SagaEventHandler;
import org.axonframework.modelling.saga.StartSaga;
import org.axonframework.spring.stereotype.Saga;

import java.time.LocalDate;

/**
 * Saga für den Vertrags-Bestellprozess.
 * <p>
 * AXON SAGA:
 * Sagas koordinieren langlebige Geschäftsprozesse über mehrere Aggregates hinweg.
 * Sie sind event-gesteuert und zustandsbehaftet.
 * <p>
 * WICHTIGE KONZEPTE:
 * <p>
 * 1. @Saga: Markiert diese Klasse als Axon Saga
 * <p>
 * 2. @StartSaga: Startet eine neue Saga-Instanz für ein Event
 * <p>
 * 3. @EndSaga: Beendet die Saga-Instanz
 * <p>
 * 4. @SagaEventHandler: Verarbeitet Events innerhalb der Saga
 * <p>
 * 5. Association: Sagas nutzen AssociationValues um Events zuzuordnen
 *    (hier: vertragsId)
 * <p>
 * WANN SAGAS VERWENDEN:
 * - Koordination mehrerer Aggregates
 * - Langlebige Geschäftsprozesse
 * - Kompensations-Logik bei Fehlern
 * - Orchestrierung von Commands basierend auf Events
 * <p>
 * SAGA vs. AGGREGATE:
 * - Aggregate: Sichern Konsistenz INNERHALB einer Grenze
 * - Saga: Koordinieren Prozesse ZWISCHEN Aggregates
 * <p>
 * WICHTIG: Sagas sollten idempotent sein, da Events mehrfach verarbeitet
 * werden können!
 */
@Saga
@NoArgsConstructor
@Slf4j
public class VertragsBestellSaga {

    /**
     * AXON: Saga-State wird automatisch persistiert.
     * Diese Felder überleben Application-Restarts.
     */
    private VertragsId vertragsId;
    private boolean pruefungErfolgreich;

    /**
     * AXON @StartSaga:
     * Startet eine neue Saga-Instanz wenn ein Vertrag beantragt wird.
     * <p>
     * associationProperty: Definiert den Schlüssel für das Event-Routing.
     * Alle nachfolgenden Events mit derselben vertragsId werden an diese
     * Saga-Instanz geleitet.
     */
    @StartSaga
    @SagaEventHandler(associationProperty = "vertragsId")
    public void handle(final VertragBeantragtEvent event, final CommandGateway commandGateway) {
        log.info("SAGA GESTARTET: Vertrag {} wurde beantragt", event.vertragsId().wert());

        this.vertragsId = event.vertragsId();

        // SAGA ORCHESTRIERUNG:
        // Automatisch eine Prüfung starten
        // In einer realen Anwendung könnte hier eine externe Service-Anfrage
        // oder ein Timer für verzögerte Verarbeitung gestartet werden

        log.info("SAGA: Sende VertragPruefenCommand für Vertrag {}", event.vertragsId().wert());

        // Simulierte Bonitätsprüfung (in Realität: Aufruf eines externen Services)
        final boolean bonitaetOk = simuliereBonitaetspruefung(event);

        commandGateway.send(new VertragPruefenCommand(
            event.vertragsId(),
            bonitaetOk
        ));
    }

    /**
     * AXON @SagaEventHandler:
     * Reagiert auf VertragGeprueftEvent innerhalb der laufenden Saga.
     * <p>
     * Die Saga-Instanz wird anhand der vertragsId identifiziert.
     */
    @SagaEventHandler(associationProperty = "vertragsId")
    public void handle(final VertragGeprueftEvent event, final CommandGateway commandGateway) {
        log.info("SAGA: Vertrag {} wurde geprüft. Ergebnis: {}",
            event.vertragsId().wert(), event.pruefungErfolgreich());

        if (event.pruefungErfolgreich()) {
            // SAGA ORCHESTRIERUNG:
            // Bei erfolgreicher Prüfung → Vertrag automatisch aktivieren
            log.info("SAGA: Sende VertragAktivierenCommand für Vertrag {}", event.vertragsId().wert());

            commandGateway.send(new VertragAktivierenCommand(
                event.vertragsId(),
                LocalDate.now().plusDays(7) // Aktivierung in 7 Tagen
            ));
        } else {
            // Bei negativer Prüfung wird VertragAbgelehntEvent folgen
            log.warn("SAGA: Vertrag {} wurde abgelehnt", event.vertragsId().wert());
        }
    }

    /**
     * AXON @EndSaga:
     * Beendet die Saga bei erfolgreicher Aktivierung.
     * <p>
     * Die Saga-Instanz wird aus dem Saga-Store entfernt.
     * Ressourcen werden freigegeben.
     */
    @EndSaga
    @SagaEventHandler(associationProperty = "vertragsId")
    public void handle(final VertragAktiviertEvent event) {
        log.info("SAGA BEENDET: Vertrag {} wurde aktiviert am {}",
            event.vertragsId().wert(), event.aktivierungsdatum());

        // Saga endet automatisch durch @EndSaga
        // Keine weiteren Events werden für diese Saga-Instanz verarbeitet
    }

    /**
     * Alternative Saga-Beendigung bei Ablehnung.
     */
    @EndSaga
    @SagaEventHandler(associationProperty = "vertragsId")
    public void handle(final VertragAbgelehntEvent event) {
        log.info("SAGA BEENDET: Vertrag {} wurde abgelehnt. Grund: {}",
            event.vertragsId().wert(), event.ablehnungsgrund());

        // In einer realen Anwendung könnte hier eine Kompensation stattfinden:
        // - E-Mail an Kunden senden
        // - Kundenkonto aktualisieren
        // - Externe Systeme benachrichtigen
    }

    /**
     * Auch bei Kündigung soll die Saga beendet werden (optional).
     */
    @EndSaga
    @SagaEventHandler(associationProperty = "vertragsId")
    public void handle(final VertragGekuendigtEvent event) {
        log.info("SAGA BEENDET: Vertrag {} wurde gekündigt am {}",
            event.vertragsId().wert(), event.kuendigungsdatum());
    }

    /**
     * Simulierte Bonitätsprüfung.
     * In einer realen Anwendung würde dies einen externen Service aufrufen.
     * <p>
     * WICHTIG: Externe Service-Aufrufe in Sagas sollten asynchron erfolgen!
     */
    private boolean simuliereBonitaetspruefung(final VertragBeantragtEvent event) {
        // Einfache Regel: Verträge über 50 EUR werden genauer geprüft
        // 80% Erfolgsquote bei teuren Tarifen
        if (event.monatlicheGebuehr().betrag().doubleValue() > 50.0) {
            return event.vertragsId().wert().hashCode() % 10 < 8;
        }
        return true; // Günstige Tarife werden immer genehmigt
    }
}

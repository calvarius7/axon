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
import org.axonframework.modelling.saga.SagaLifecycle;
import org.axonframework.modelling.saga.StartSaga;
import org.axonframework.spring.stereotype.Saga;

import java.time.LocalDate;

/**
 * Saga für den Vertrags-Bestellprozess.
 *
 * AXON SAGA:
 * Sagas koordinieren langlebige Geschäftsprozesse über mehrere Aggregates hinweg.
 * Sie sind event-gesteuert und zustandsbehaftet.
 *
 * WICHTIGE KONZEPTE:
 *
 * 1. @Saga: Markiert diese Klasse als Axon Saga
 *
 * 2. @StartSaga: Startet eine neue Saga-Instanz für ein Event
 *
 * 3. @EndSaga: Beendet die Saga-Instanz
 *
 * 4. @SagaEventHandler: Verarbeitet Events innerhalb der Saga
 *
 * 5. Association: Sagas nutzen AssociationValues um Events zuzuordnen
 *    (hier: vertragsId)
 *
 * WANN SAGAS VERWENDEN:
 * - Koordination mehrerer Aggregates
 * - Langlebige Geschäftsprozesse
 * - Kompensations-Logik bei Fehlern
 * - Orchestrierung von Commands basierend auf Events
 *
 * SAGA vs. AGGREGATE:
 * - Aggregate: Sichern Konsistenz INNERHALB einer Grenze
 * - Saga: Koordinieren Prozesse ZWISCHEN Aggregates
 *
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
     * AXON: CommandGateway wird von Axon injiziert.
     * Sagas können Commands an Aggregates senden.
     *
     * @Autowired funktioniert nicht in Sagas!
     * Stattdessen wird die Injection über @Inject durchgeführt,
     * aber wir verwenden hier Constructor-Injection in der Resource.
     */
    private transient CommandGateway commandGateway;

    /**
     * AXON @StartSaga:
     * Startet eine neue Saga-Instanz wenn ein Vertrag beantragt wird.
     *
     * associationProperty: Definiert den Schlüssel für das Event-Routing.
     * Alle nachfolgenden Events mit derselben vertragsId werden an diese
     * Saga-Instanz geleitet.
     */
    @StartSaga
    @SagaEventHandler(associationProperty = "vertragsId")
    public void handle(VertragBeantragtEvent event, CommandGateway commandGateway) {
        log.info("SAGA GESTARTET: Vertrag {} wurde beantragt", event.vertragsId().wert());

        this.vertragsId = event.vertragsId();
        this.commandGateway = commandGateway;

        // SAGA ORCHESTRIERUNG:
        // Automatisch eine Prüfung starten
        // In einer realen Anwendung könnte hier eine externe Service-Anfrage
        // oder ein Timer für verzögerte Verarbeitung gestartet werden

        log.info("SAGA: Sende VertragPruefenCommand für Vertrag {}", event.vertragsId().wert());

        // Simulierte Bonitätsprüfung (in Realität: Aufruf eines externen Services)
        boolean bonitaetOk = simuliereBonitaetspruefung(event);

        commandGateway.send(new VertragPruefenCommand(
            event.vertragsId(),
            bonitaetOk
        ));
    }

    /**
     * AXON @SagaEventHandler:
     * Reagiert auf VertragGeprueftEvent innerhalb der laufenden Saga.
     *
     * Die Saga-Instanz wird anhand der vertragsId identifiziert.
     */
    @SagaEventHandler(associationProperty = "vertragsId")
    public void handle(VertragGeprueftEvent event) {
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
     *
     * Die Saga-Instanz wird aus dem Saga-Store entfernt.
     * Ressourcen werden freigegeben.
     */
    @EndSaga
    @SagaEventHandler(associationProperty = "vertragsId")
    public void handle(VertragAktiviertEvent event) {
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
    public void handle(VertragAbgelehntEvent event) {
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
    public void handle(VertragGekuendigtEvent event) {
        log.info("SAGA BEENDET: Vertrag {} wurde gekündigt am {}",
            event.vertragsId().wert(), event.kuendigungsdatum());
    }

    /**
     * Simulierte Bonitätsprüfung.
     * In einer realen Anwendung würde dies einen externen Service aufrufen.
     *
     * WICHTIG: Externe Service-Aufrufe in Sagas sollten asynchron erfolgen!
     */
    private boolean simuliereBonitaetspruefung(VertragBeantragtEvent event) {
        // Einfache Regel: Verträge über 50 EUR werden genauer geprüft
        // 80% Erfolgsquote bei teuren Tarifen
        if (event.monatlicheGebuehr().betrag().doubleValue() > 50.0) {
            return event.vertragsId().wert().hashCode() % 10 < 8;
        }
        return true; // Günstige Tarife werden immer genehmigt
    }
}

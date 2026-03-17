package limmoor.axon.domain.aggregates;

import limmoor.axon.domain.commands.KundeAdresseAendernCommand;
import limmoor.axon.domain.commands.KundeAnlegenCommand;
import limmoor.axon.domain.events.KundeAdresseGeaendertEvent;
import limmoor.axon.domain.events.KundeAngelegtEvent;
import limmoor.axon.domain.valueobjects.Adresse;
import limmoor.axon.domain.valueobjects.KundenId;
import lombok.Getter;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

/**
 * Aggregate für die Kunde-Entität.
 * <p>
 * AXON AGGREGATE:
 * - @Aggregate markiert diese Klasse als Axon Aggregate
 * - Ein Aggregate ist die zentrale Einheit für Konsistenz in CQRS/ES
 * - Alle Zustandsänderungen erfolgen durch Events (Event Sourcing)
 * - Aggregates sollten klein und fokussiert sein (DDD)
 * <p>
 * WICHTIGE KONZEPTE:
 * 1. @AggregateIdentifier: Markiert die eindeutige ID des Aggregates
 * 2. @CommandHandler: Verarbeitet Commands und validiert Business Rules
 * 3. @EventSourcingHandler: Ändert den internen Zustand basierend auf Events
 * 4. AggregateLifecycle.apply(): Publiziert Events
 * <p>
 * PATTERN:
 * Command → Validierung → apply(Event) → EventSourcingHandler aktualisiert State
 * <p>
 * Der Aggregate-Zustand wird NICHT in einer Datenbank gespeichert,
 * sondern durch Replay aller Events rekonstruiert!
 */
@Aggregate
@Getter
public class KundeAggregate {

    /**
     * AXON: Die @AggregateIdentifier markiert die eindeutige ID.
     * Axon verwendet diese für das Routing von Commands zu Aggregate-Instanzen.
     */
    @AggregateIdentifier
    private KundenId kundenId;

    /**
     * Aggregate-State (wird durch Event Sourcing aufgebaut).
     * <p>
     * EVENT SOURCING:
     * Der State wird NICHT in einer DB persistiert, sondern durch Event-Replay
     * rekonstruiert. Deshalb ist es normal, dass manche Felder nur "assigned"
     * werden - sie sind trotzdem wichtig für die Aggregate-Integrität!
     */
    private String vorname;
    private String nachname;
    private String email;
    private Adresse adresse;

    /**
     * AXON: Default Constructor ist erforderlich für Axon's Aggregate-Rekonstruktion.
     * Wird verwendet, wenn das Aggregate aus Events wiederhergestellt wird.
     */
    protected KundeAggregate() {
        // Axon benötigt einen Default Constructor
    }

    /**
     * AXON COMMAND HANDLER - Constructor:
     * Dieser Constructor ist ein CommandHandler für das Anlegen eines neuen Kunden.
     * <p>
     * WICHTIG:
     * - Hier findet die Business-Logik-Validierung statt
     * - Es wird KEIN State direkt geändert
     * - Stattdessen wird ein Event publiziert mit apply()
     * - Das Event wird dann vom EventSourcingHandler verarbeitet
     *
     * @CommandHandler auf einem Constructor erzeugt eine neue Aggregate-Instanz
     */
    @CommandHandler
    public KundeAggregate(final KundeAnlegenCommand command) {
        // Business-Validierung
        if (command.email() != null && !command.email().contains("@")) {
            throw new IllegalArgumentException("Ungültige E-Mail-Adresse");
        }

        // Event publizieren - dies wird im Event Store gespeichert
        // und an alle Event Handlers verteilt
        AggregateLifecycle.apply(new KundeAngelegtEvent(
            command.kundenId(),
            command.vorname(),
            command.nachname(),
            command.email(),
            command.adresse()
        ));
    }

    /**
     * AXON COMMAND HANDLER - Method:
     * CommandHandler für das Ändern der Adresse.
     * <p>
     * WICHTIG:
     * - Hat Zugriff auf den aktuellen Aggregate-State (this.adresse)
     * - Kann Business Rules prüfen
     * - Publiziert Event, wenn Validierung erfolgreich
     */
    @CommandHandler
    public void handle(final KundeAdresseAendernCommand command) {
        // Business-Validierung
        if (command.neueAdresse().equals(this.adresse)) {
            // Keine Änderung notwendig
            return;
        }

        // Event publizieren
        AggregateLifecycle.apply(new KundeAdresseGeaendertEvent(
            command.kundenId(),
            this.adresse,
            command.neueAdresse()
        ));
    }

    /**
     * AXON EVENT SOURCING HANDLER:
     * Aktualisiert den internen Zustand des Aggregates basierend auf Events.
     * <p>
     * WICHTIG:
     * - Wird aufgerufen wenn Events applied werden (synchron)
     * - Wird auch beim Wiederaufbau des Aggregates aus dem Event Store aufgerufen
     * - KEINE Business-Logik hier - nur State-Updates!
     * - KEINE Seiteneffekte (DB-Zugriffe, externe Calls, etc.)
     * - Muss deterministisch sein (immer gleicher Output bei gleichem Input)
     * <p>
     * Event Sourcing bedeutet: Der Aggregate-State existiert nur im Speicher
     * und wird bei Bedarf aus allen Events rekonstruiert.
     */
    @EventSourcingHandler
    public void on(final KundeAngelegtEvent event) {
        this.kundenId = event.kundenId();
        this.vorname = event.vorname();
        this.nachname = event.nachname();
        this.email = event.email();
        this.adresse = event.adresse();
    }

    @EventSourcingHandler
    public void on(final KundeAdresseGeaendertEvent event) {
        this.adresse = event.neueAdresse();
    }

}

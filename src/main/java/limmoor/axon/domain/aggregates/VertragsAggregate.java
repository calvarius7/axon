package limmoor.axon.domain.aggregates;

import limmoor.axon.domain.commands.VertragAktivierenCommand;
import limmoor.axon.domain.commands.VertragBeantragenCommand;
import limmoor.axon.domain.commands.VertragKuendigenCommand;
import limmoor.axon.domain.commands.VertragPruefenCommand;
import limmoor.axon.domain.events.*;
import limmoor.axon.domain.valueobjects.*;
import lombok.Getter;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Aggregate für Verträge.
 * <p>
 * Demonstriert State-Transitions und komplexere Business-Logik.
 * Ein Vertrag durchläuft verschiedene Stati:
 * BEANTRAGT → GEPRUEFT → AKTIVIERT → (GEKUENDIGT)
 */
@Aggregate
@Getter
public class VertragsAggregate {

    @AggregateIdentifier
    private VertragsId vertragsId;

    private KundenId kundenId;
    private Produkttyp produkttyp;
    private Internetgeschwindigkeit geschwindigkeit;
    private Geldwert monatlicheGebuehr;
    private Vertragsstatus status;
    private LocalDate aktivierungsdatum;
    private LocalDate kuendigungsdatum;

    protected VertragsAggregate() {
    }

    /**
     * Constructor CommandHandler zum Beantragen eines Vertrags.
     */
    @CommandHandler
    public VertragsAggregate(VertragBeantragenCommand command) {
        // Business-Logik: Produkt-Details aus Produkttyp ableiten
        Internetgeschwindigkeit geschwindigkeit = ermittleGeschwindigkeit(command.produkttyp());
        Geldwert monatlicheGebuehr = ermittleGebuehr(command.produkttyp());

        AggregateLifecycle.apply(new VertragBeantragtEvent(
            command.vertragsId(),
            command.kundenId(),
            command.produkttyp(),
            geschwindigkeit,
            monatlicheGebuehr
        ));
    }

    /**
     * CommandHandler zum Prüfen des Vertrags.
     * <p>
     * AXON: Zeigt State-basierte Validierung.
     * Der Aggregate hat Zugriff auf seinen aktuellen Status.
     */
    @CommandHandler
    public void handle(VertragPruefenCommand command) {
        // Business Rule: Vertrag muss im Status BEANTRAGT sein
        if (this.status != Vertragsstatus.BEANTRAGT) {
            throw new IllegalStateException(
                "Vertrag kann nur im Status BEANTRAGT geprüft werden. Aktueller Status: " + this.status
            );
        }

        if (command.pruefungErfolgreich()) {
            AggregateLifecycle.apply(new VertragGeprueftEvent(
                command.vertragsId(),
                true,
                "Bonitätsprüfung erfolgreich"
            ));
        } else {
            AggregateLifecycle.apply(new VertragAbgelehntEvent(
                command.vertragsId(),
                "Bonitätsprüfung fehlgeschlagen"
            ));
        }
    }

    /**
     * CommandHandler zum Aktivieren des Vertrags.
     */
    @CommandHandler
    public void handle(VertragAktivierenCommand command) {
        // Business Rule: Vertrag muss geprüft sein
        if (this.status != Vertragsstatus.GEPRUEFT) {
            throw new IllegalStateException(
                "Vertrag kann nur im Status GEPRUEFT aktiviert werden. Aktueller Status: " + this.status
            );
        }

        // Business Rule: Aktivierungsdatum darf nicht in der Vergangenheit liegen
        if (command.aktivierungsdatum().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Aktivierungsdatum darf nicht in der Vergangenheit liegen");
        }

        AggregateLifecycle.apply(new VertragAktiviertEvent(
            command.vertragsId(),
            command.aktivierungsdatum()
        ));
    }

    /**
     * CommandHandler zum Kündigen des Vertrags.
     */
    @CommandHandler
    public void handle(VertragKuendigenCommand command) {
        // Business Rule: Nur aktive Verträge können gekündigt werden
        if (this.status != Vertragsstatus.AKTIVIERT) {
            throw new IllegalStateException(
                "Nur aktive Verträge können gekündigt werden. Aktueller Status: " + this.status
            );
        }

        // Business Rule: Kündigungsdatum muss nach Aktivierung liegen
        if (command.kuendigungsdatum().isBefore(this.aktivierungsdatum)) {
            throw new IllegalArgumentException("Kündigungsdatum muss nach Aktivierungsdatum liegen");
        }

        AggregateLifecycle.apply(new VertragGekuendigtEvent(
            command.vertragsId(),
            command.kuendigungsdatum(),
            command.kuendigungsgrund()
        ));
    }

    // ========== Event Sourcing Handlers ==========

    @EventSourcingHandler
    public void on(VertragBeantragtEvent event) {
        this.vertragsId = event.vertragsId();
        this.kundenId = event.kundenId();
        this.produkttyp = event.produkttyp();
        this.geschwindigkeit = event.geschwindigkeit();
        this.monatlicheGebuehr = event.monatlicheGebuehr();
        this.status = Vertragsstatus.BEANTRAGT;
    }

    @EventSourcingHandler
    public void on(VertragGeprueftEvent event) {
        this.status = Vertragsstatus.GEPRUEFT;
    }

    @EventSourcingHandler
    public void on(VertragAbgelehntEvent event) {
        this.status = Vertragsstatus.GEKUENDIGT; // Abgelehnte Verträge als gekündigt markieren
    }

    @EventSourcingHandler
    public void on(VertragAktiviertEvent event) {
        this.status = Vertragsstatus.AKTIVIERT;
        this.aktivierungsdatum = event.aktivierungsdatum();
    }

    @EventSourcingHandler
    public void on(VertragGekuendigtEvent event) {
        this.status = Vertragsstatus.GEKUENDIGT;
        this.kuendigungsdatum = event.kuendigungsdatum();
    }

    // ========== Business-Logik Helper-Methoden ==========

    /**
     * DDD: Domain-Logik sollte im Aggregate gekapselt sein.
     * Diese Methode ermittelt die Geschwindigkeit basierend auf dem Produkttyp.
     */
    private Internetgeschwindigkeit ermittleGeschwindigkeit(Produkttyp produkttyp) {
        return switch (produkttyp) {
            case DSL_BASIC -> new Internetgeschwindigkeit(
                BigDecimal.valueOf(16), BigDecimal.valueOf(2.4)
            );
            case DSL_PREMIUM -> new Internetgeschwindigkeit(
                BigDecimal.valueOf(50), BigDecimal.valueOf(10)
            );
            case GLASFASER_100 -> new Internetgeschwindigkeit(
                BigDecimal.valueOf(100), BigDecimal.valueOf(40)
            );
            case GLASFASER_500 -> new Internetgeschwindigkeit(
                BigDecimal.valueOf(500), BigDecimal.valueOf(100)
            );
            case GLASFASER_1000 -> new Internetgeschwindigkeit(
                BigDecimal.valueOf(1000), BigDecimal.valueOf(200)
            );
        };
    }

    /**
     * Ermittelt die monatliche Gebühr basierend auf dem Produkttyp.
     */
    private Geldwert ermittleGebuehr(Produkttyp produkttyp) {
        return switch (produkttyp) {
            case DSL_BASIC -> Geldwert.euro(29.99);
            case DSL_PREMIUM -> Geldwert.euro(39.99);
            case GLASFASER_100 -> Geldwert.euro(49.99);
            case GLASFASER_500 -> Geldwert.euro(69.99);
            case GLASFASER_1000 -> Geldwert.euro(89.99);
        };
    }
}

package limmoor.axon.domain.aggregates;

import limmoor.axon.domain.commands.*;
import limmoor.axon.domain.events.*;
import limmoor.axon.domain.valueobjects.*;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Unit-Test für VertragsAggregate mit Axon Test Framework.
 *
 * AXON TEST FRAMEWORK:
 * Das Axon Test Framework bietet eine fluent API zum Testen von Aggregates.
 *
 * Pattern:
 * given() → when() → expectEvents() / expectException()
 *
 * WICHTIG:
 * - Diese Tests sind reine Unit-Tests (kein Spring Context)
 * - Sehr schnell und isoliert
 * - Testen nur Aggregate-Logik
 * - Event Sourcing wird simuliert
 *
 * Das Test Framework:
 * 1. Baut Aggregate-State aus given() Events auf
 * 2. Führt when() Command aus
 * 3. Prüft ob erwartete Events publiziert wurden
 */
class VertragsAggregateTest {

    private FixtureConfiguration<VertragsAggregate> fixture;

    /**
     * AXON TEST FIXTURE:
     * AggregateTestFixture ist der Einstiegspunkt für Aggregate-Tests.
     * Es simuliert den kompletten Axon-Stack für ein Aggregate.
     */
    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(VertragsAggregate.class);
    }

    /**
     * TEST: Vertrag beantragen.
     *
     * Testet:
     * - Command Handler (Constructor)
     * - Event wird korrekt publiziert
     * - Alle Event-Daten sind korrekt
     */
    @Test
    void sollteVertragBeantragen() {
        // Given
        VertragsId vertragsId = VertragsId.neu();
        KundenId kundenId = KundenId.neu();

        // When
        fixture.givenNoPriorActivity()
            .when(new VertragBeantragenCommand(
                vertragsId,
                kundenId,
                Produkttyp.GLASFASER_500
            ))
            // Then - Erwartetes Event
            .expectEvents(new VertragBeantragtEvent(
                vertragsId,
                kundenId,
                Produkttyp.GLASFASER_500,
                new Internetgeschwindigkeit(
                    BigDecimal.valueOf(500),
                    BigDecimal.valueOf(100)
                ),
                Geldwert.euro(69.99)
            ));
    }

    /**
     * TEST: Vertrag prüfen - Erfolgreicher Fall.
     *
     * Demonstriert:
     * - given() mit vorherigen Events (Aggregate-State aufbauen)
     * - State-basierte Business-Logik
     */
    @Test
    void sollteVertragErfolgreichPruefen() {
        // Given - Vertrag wurde bereits beantragt
        VertragsId vertragsId = VertragsId.neu();
        KundenId kundenId = KundenId.neu();

        fixture.given(new VertragBeantragtEvent(
                vertragsId,
                kundenId,
                Produkttyp.DSL_BASIC,
                new Internetgeschwindigkeit(BigDecimal.valueOf(16), BigDecimal.valueOf(2.4)),
                Geldwert.euro(29.99)
            ))
            // When - Vertrag wird geprüft
            .when(new VertragPruefenCommand(vertragsId, true))
            // Then - VertragGeprueftEvent wird publiziert
            .expectEvents(new VertragGeprueftEvent(
                vertragsId,
                true,
                "Bonitätsprüfung erfolgreich"
            ));
    }

    /**
     * TEST: Vertrag ablehnen.
     */
    @Test
    void sollteVertragAblehnen() {
        // Given
        VertragsId vertragsId = VertragsId.neu();
        KundenId kundenId = KundenId.neu();

        fixture.given(new VertragBeantragtEvent(
                vertragsId,
                kundenId,
                Produkttyp.GLASFASER_1000,
                new Internetgeschwindigkeit(BigDecimal.valueOf(1000), BigDecimal.valueOf(200)),
                Geldwert.euro(89.99)
            ))
            // When - Prüfung schlägt fehl
            .when(new VertragPruefenCommand(vertragsId, false))
            // Then - Vertrag wird abgelehnt
            .expectEvents(new VertragAbgelehntEvent(
                vertragsId,
                "Bonitätsprüfung fehlgeschlagen"
            ));
    }

    /**
     * TEST: Vertrag aktivieren.
     */
    @Test
    void sollteVertragAktivieren() {
        // Given - Vertrag wurde beantragt und geprüft
        VertragsId vertragsId = VertragsId.neu();
        KundenId kundenId = KundenId.neu();
        LocalDate aktivierungsdatum = LocalDate.now().plusDays(7);

        fixture.given(
                new VertragBeantragtEvent(
                    vertragsId,
                    kundenId,
                    Produkttyp.GLASFASER_100,
                    new Internetgeschwindigkeit(BigDecimal.valueOf(100), BigDecimal.valueOf(40)),
                    Geldwert.euro(49.99)
                ),
                new VertragGeprueftEvent(vertragsId, true, "OK")
            )
            // When - Vertrag wird aktiviert
            .when(new VertragAktivierenCommand(vertragsId, aktivierungsdatum))
            // Then
            .expectEvents(new VertragAktiviertEvent(vertragsId, aktivierungsdatum));
    }

    /**
     * TEST: Business Rule Validierung.
     *
     * Vertrag kann nur im Status BEANTRAGT geprüft werden.
     */
    @Test
    void sollteVertragNichtPruefenWennNichtImStatusBeantragt() {
        // Given - Vertrag ist bereits aktiviert
        VertragsId vertragsId = VertragsId.neu();
        KundenId kundenId = KundenId.neu();

        fixture.given(
                new VertragBeantragtEvent(
                    vertragsId,
                    kundenId,
                    Produkttyp.DSL_PREMIUM,
                    new Internetgeschwindigkeit(BigDecimal.valueOf(50), BigDecimal.valueOf(10)),
                    Geldwert.euro(39.99)
                ),
                new VertragGeprueftEvent(vertragsId, true, "OK"),
                new VertragAktiviertEvent(vertragsId, LocalDate.now())
            )
            // When - Versuch, aktivierten Vertrag zu prüfen
            .when(new VertragPruefenCommand(vertragsId, true))
            // Then - IllegalStateException wird geworfen
            .expectException(IllegalStateException.class)
            .expectExceptionMessage("Vertrag kann nur im Status BEANTRAGT geprüft werden");
    }

    /**
     * TEST: Vertrag kündigen.
     */
    @Test
    void sollteAktivenVertragKuendigen() {
        // Given - Aktiver Vertrag
        VertragsId vertragsId = VertragsId.neu();
        KundenId kundenId = KundenId.neu();
        LocalDate aktivierungsdatum = LocalDate.now();
        LocalDate kuendigungsdatum = LocalDate.now().plusMonths(3);

        fixture.given(
                new VertragBeantragtEvent(
                    vertragsId,
                    kundenId,
                    Produkttyp.GLASFASER_500,
                    new Internetgeschwindigkeit(BigDecimal.valueOf(500), BigDecimal.valueOf(100)),
                    Geldwert.euro(69.99)
                ),
                new VertragGeprueftEvent(vertragsId, true, "OK"),
                new VertragAktiviertEvent(vertragsId, aktivierungsdatum)
            )
            // When - Kündigung
            .when(new VertragKuendigenCommand(
                vertragsId,
                kuendigungsdatum,
                "Umzug"
            ))
            // Then
            .expectEvents(new VertragGekuendigtEvent(
                vertragsId,
                kuendigungsdatum,
                "Umzug"
            ));
    }

    /**
     * TEST: Business Rule - Nur aktive Verträge können gekündigt werden.
     */
    @Test
    void sollteNichtAktivenVertragNichtKuendigen() {
        // Given - Vertrag ist nur beantragt, nicht aktiviert
        VertragsId vertragsId = VertragsId.neu();
        KundenId kundenId = KundenId.neu();

        fixture.given(
                new VertragBeantragtEvent(
                    vertragsId,
                    kundenId,
                    Produkttyp.DSL_BASIC,
                    new Internetgeschwindigkeit(BigDecimal.valueOf(16), BigDecimal.valueOf(2.4)),
                    Geldwert.euro(29.99)
                )
            )
            // When - Versuch zu kündigen
            .when(new VertragKuendigenCommand(
                vertragsId,
                LocalDate.now(),
                "Test"
            ))
            // Then - Exception
            .expectException(IllegalStateException.class)
            .expectExceptionMessage("Nur aktive Verträge können gekündigt werden");
    }
}

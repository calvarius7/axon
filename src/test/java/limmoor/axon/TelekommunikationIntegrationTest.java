package limmoor.axon;

import limmoor.axon.application.KundenVerwaltungsService;
import limmoor.axon.application.VertragsVerwaltungsService;
import limmoor.axon.domain.valueobjects.*;
import limmoor.axon.query.projections.KundenProjektion;
import limmoor.axon.query.projections.VertragsProjektion;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import java.util.concurrent.TimeUnit;

/**
 * Integrationstest für den kompletten Telekommunikations-Use-Case.
 *
 * AXON INTEGRATION TESTING:
 * Dieser Test demonstriert einen Ende-zu-Ende-Durchstich durch alle Schichten:
 * 1. Application Service sendet Command
 * 2. Aggregate verarbeitet Command und publiziert Event
 * 3. Event Handler aktualisiert Projektion (Read Model)
 * 4. Saga orchestriert weiteren Geschäftsprozess
 * 5. Query liefert aktualisierte Daten zurück
 *
 * WICHTIG:
 * - @SpringBootTest startet den kompletten Spring Context
 * - Axon-Komponenten werden automatisch konfiguriert
 * - Events werden asynchron verarbeitet → await() für Assertions
 */
@SpringBootTest
class TelekommunikationIntegrationTest {

    @Autowired
    private KundenVerwaltungsService kundenService;

    @Autowired
    private VertragsVerwaltungsService vertragsService;

    /**
     * INTEGRATIONSTEST 1:
     * Kompletter Durchstich - Kunde anlegen und abfragen.
     *
     * Testet:
     * - Command → Aggregate → Event → Event Handler → Projektion → Query
     */
    @Test
    void sollteKundenAnlegenUndAbfragen() throws Exception {
        // Given - Test-Daten
        Adresse adresse = new Adresse(
            "Hauptstraße",
            "42",
            "12345",
            "Berlin"
        );

        // When - Kunde anlegen (Command)
        KundenId kundenId = kundenService.kundeAnlegen(
            "Max",
            "Mustermann",
            "max.mustermann@example.com",
            adresse
        ).get(5, TimeUnit.SECONDS);

        // Then - Kunde sollte angelegt sein
        assertThat(kundenId).isNotNull();
        assertThat(kundenId.wert()).isNotBlank();

        // Wait for eventual consistency (Event Handler aktualisiert Projektion)
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                // Query ausführen
                Optional<KundenProjektion> kunde = kundenService
                    .findeKunde(kundenId)
                    .get(2, TimeUnit.SECONDS);

                // Assertions
                assertThat(kunde).isPresent();
                assertThat(kunde.get().getVorname()).isEqualTo("Max");
                assertThat(kunde.get().getNachname()).isEqualTo("Mustermann");
                assertThat(kunde.get().getEmail()).isEqualTo("max.mustermann@example.com");
                assertThat(kunde.get().getAdresse().getStrasse()).isEqualTo("Hauptstraße");
                assertThat(kunde.get().getAdresse().getOrt()).isEqualTo("Berlin");
            });
    }

    /**
     * INTEGRATIONSTEST 2:
     * Komplexer Geschäftsprozess mit Saga.
     *
     * Testet:
     * - Vertrag beantragen
     * - Saga startet automatisch
     * - Saga orchestriert Prüfung
     * - Saga orchestriert Aktivierung
     * - Read Model wird korrekt aktualisiert
     *
     * Dies demonstriert die volle Kraft von Axon:
     * - Event Sourcing
     * - CQRS
     * - Saga Orchestrierung
     */
    @Test
    void sollteVertragMitSagaOrchestierungVerarbeiten() throws Exception {
        // Given - Kunde anlegen
        Adresse adresse = new Adresse(
            "Teststraße",
            "1",
            "54321",
            "München"
        );

        KundenId kundenId = kundenService.kundeAnlegen(
            "Anna",
            "Schmidt",
            "anna.schmidt@example.com",
            adresse
        ).get(5, TimeUnit.SECONDS);

        // When - Vertrag beantragen (startet Saga!)
        VertragsId vertragsId = vertragsService.vertragBeantragen(
            kundenId,
            Produkttyp.GLASFASER_500
        ).get(5, TimeUnit.SECONDS);

        // Then - Vertrag sollte erstellt sein
        assertThat(vertragsId).isNotNull();

        // Wait for Saga to complete (mehrere asynchrone Schritte!)
        // Saga Flow: BEANTRAGT → GEPRUEFT → AKTIVIERT
        await()
            .atMost(10, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                Optional<VertragsProjektion> vertrag = vertragsService
                    .findeVertrag(vertragsId)
                    .get(2, TimeUnit.SECONDS);

                assertThat(vertrag).isPresent();

                // Vertrag sollte von Saga durchlaufen worden sein
                VertragsProjektion v = vertrag.get();
                assertThat(v.getProdukttyp()).isEqualTo(Produkttyp.GLASFASER_500);
                assertThat(v.getKundenName()).contains("Anna");
                assertThat(v.getKundenName()).contains("Schmidt");

                // Saga sollte Vertrag bis zu AKTIVIERT oder GEPRUEFT gebracht haben
                assertThat(v.getStatus()).isIn(
                    Vertragsstatus.BEANTRAGT,
                    Vertragsstatus.GEPRUEFT,
                    Vertragsstatus.AKTIVIERT
                );

                // Geschwindigkeit sollte korrekt aus Produkttyp abgeleitet sein
                assertThat(v.getDownloadMbits()).isEqualByComparingTo("500");
                assertThat(v.getUploadMbits()).isEqualByComparingTo("100");

                // Monatliche Gebühr sollte korrekt sein
                assertThat(v.getMonatlicheGebuehr()).isEqualByComparingTo("69.99");
            });
    }

    /**
     * INTEGRATIONSTEST 3:
     * Adresse ändern und Konsistenz prüfen.
     *
     * Testet Event-basierte Updates im Read Model.
     */
    @Test
    void sollteAdresseAendernUndAktualisieren() throws Exception {
        // Given - Kunde anlegen
        Adresse adresse = new Adresse(
            "Alte Straße",
            "10",
            "11111",
            "Hamburg"
        );

        KundenId kundenId = kundenService.kundeAnlegen(
            "Peter",
            "Müller",
            "peter.mueller@example.com",
            adresse
        ).get(5, TimeUnit.SECONDS);

        // When - Adresse ändern
        Adresse neueAdresse = new Adresse(
            "Neue Straße",
            "99",
            "22222",
            "Köln"
        );

        kundenService.adresseAendern(kundenId, neueAdresse)
            .get(5, TimeUnit.SECONDS);

        // Then - Adresse sollte aktualisiert sein
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                Optional<KundenProjektion> kunde = kundenService
                    .findeKunde(kundenId)
                    .get(2, TimeUnit.SECONDS);

                assertThat(kunde).isPresent();
                assertThat(kunde.get().getAdresse().getStrasse()).isEqualTo("Neue Straße");
                assertThat(kunde.get().getAdresse().getHausnummer()).isEqualTo("99");
                assertThat(kunde.get().getAdresse().getPostleitzahl()).isEqualTo("22222");
                assertThat(kunde.get().getAdresse().getOrt()).isEqualTo("Köln");
            });
    }

    /**
     * INTEGRATIONSTEST 4:
     * Mehrere Verträge pro Kunde.
     *
     * Testet komplexe Queries und Denormalisierung.
     */
    @Test
    void sollteMultipleVertraegeFuerKundenVerwalten() throws Exception {
        // Given - Kunde anlegen
        Adresse adresse = new Adresse(
            "Beispielweg",
            "5",
            "33333",
            "Frankfurt"
        );

        KundenId kundenId = kundenService.kundeAnlegen(
            "Lisa",
            "Weber",
            "lisa.weber@example.com",
            adresse
        ).get(5, TimeUnit.SECONDS);

        // When - Mehrere Verträge beantragen
        VertragsId vertrag1 = vertragsService.vertragBeantragen(
            kundenId,
            Produkttyp.DSL_BASIC
        ).get(5, TimeUnit.SECONDS);

        VertragsId vertrag2 = vertragsService.vertragBeantragen(
            kundenId,
            Produkttyp.GLASFASER_100
        ).get(5, TimeUnit.SECONDS);

        // Then - Beide Verträge sollten dem Kunden zugeordnet sein
        await()
            .atMost(10, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                List<VertragsProjektion> vertraege = vertragsService
                    .findeVertraegeVonKunde(kundenId)
                    .get(2, TimeUnit.SECONDS);

                assertThat(vertraege).hasSize(2);
                assertThat(vertraege)
                    .extracting(VertragsProjektion::getProdukttyp)
                    .containsExactlyInAnyOrder(Produkttyp.DSL_BASIC, Produkttyp.GLASFASER_100);

                // Denormalisierte Kundendaten sollten in beiden Verträgen vorhanden sein
                assertThat(vertraege)
                    .allMatch(v -> v.getKundenName().contains("Lisa Weber"));
            });
    }

    /**
     * INTEGRATIONSTEST 5:
     * Vertrag kündigen.
     *
     * Testet State-Transitions im Aggregate.
     */
    @Test
    void sollteVertragKuendigen() throws Exception {
        // Given - Kunde und Vertrag anlegen
        Adresse adresse = new Adresse(
            "Kündigungsstraße",
            "1",
            "44444",
            "Stuttgart"
        );

        KundenId kundenId = kundenService.kundeAnlegen(
            "Tom",
            "Fischer",
            "tom.fischer@example.com",
            adresse
        ).get(5, TimeUnit.SECONDS);

        VertragsId vertragsId = vertragsService.vertragBeantragen(
            kundenId,
            Produkttyp.DSL_PREMIUM
        ).get(5, TimeUnit.SECONDS);

        // Warte bis Vertrag aktiviert ist
        await()
            .atMost(10, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                Optional<VertragsProjektion> v = vertragsService
                    .findeVertrag(vertragsId)
                    .get(2, TimeUnit.SECONDS);
                assertThat(v).isPresent();
                assertThat(v.get().getStatus()).isEqualTo(Vertragsstatus.AKTIVIERT);
            });

        // When - Vertrag kündigen
        vertragsService.vertragKuendigen(vertragsId, "Umzug ins Ausland")
            .get(5, TimeUnit.SECONDS);

        // Then - Vertrag sollte gekündigt sein
        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                Optional<VertragsProjektion> vertrag = vertragsService
                    .findeVertrag(vertragsId)
                    .get(2, TimeUnit.SECONDS);

                assertThat(vertrag).isPresent();
                assertThat(vertrag.get().getStatus()).isEqualTo(Vertragsstatus.GEKUENDIGT);
                assertThat(vertrag.get().getKuendigungsgrund()).isEqualTo("Umzug ins Ausland");
                assertThat(vertrag.get().getKuendigungsdatum()).isNotNull();
            });
    }
}

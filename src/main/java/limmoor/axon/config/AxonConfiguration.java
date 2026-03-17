package limmoor.axon.config;

import org.springframework.context.annotation.Configuration;

/**
 * Axon Framework Konfiguration.
 * <p>
 * ⚠️ WICHTIG: Diese Klasse ist absichtlich (fast) leer! ⚠️
 * <p>
 * AXON AUTO-CONFIGURATION:
 * =========================
 * Der Axon Spring Boot Starter konfiguriert AUTOMATISCH alle wichtigen Komponenten:
 * <p>
 * ✅ CommandBus        - Für Command-Routing zu Aggregates
 * ✅ EventBus          - Für Event-Verteilung an Event Handlers
 * ✅ QueryBus          - Für Query-Routing zu Query Handlers
 * ✅ EventStore        - In-Memory Event Store für Event Sourcing
 * ✅ Saga-Management   - Automatische Saga-Persistierung
 * ✅ Serializer        - Jackson für JSON-Serialisierung
 * <p>
 * DU MUSST NICHTS KONFIGURIEREN! 🎉
 * <p>
 * Axon's Spring Boot Auto-Configuration macht alles für dich durch:
 * - Component Scanning (@Aggregate, @EventHandler, @QueryHandler, @Saga)
 * - Automatisches Wiring von Gateways (CommandGateway, QueryGateway)
 * - Event Store Setup (In-Memory für Development)
 * <p>
 * WANN BRAUCHST DU CUSTOM CONFIGURATION?
 * ========================================
 * <p>
 * Nur wenn du spezielle Anforderungen hast:
 * <p>
 * 1. TRACKING EVENT PROCESSORS (für Event Replay):
 *    Wenn du Event-Replay und parallele Event-Verarbeitung brauchst.
 *    Siehe: application.properties für processor-Konfiguration
 * <p>
 * 2. CUSTOM SERIALIZER:
 *    Wenn du spezielle Serialisierungs-Anforderungen hast.
 *    Standard: Jackson (bereits in application.properties konfiguriert)
 * <p>
 * 3. AXON SERVER:
 *    In Produktion würdest du Axon Server verwenden statt In-Memory.
 *    Dann: axon.axonserver.enabled=true in application.properties
 * <p>
 * 4. SNAPSHOTTING:
 *    Für Performance bei Aggregates mit vielen Events.
 * <p>
 * BEISPIELE FÜR CUSTOM CONFIGURATION:
 * ====================================
 * <p>
 * Alle Beispiele sind in der application.properties dokumentiert!
 * <p>
 * Für dieses Demo-Projekt: Keine Custom Configuration nötig! ✨
 * <p>
 * LERNZIEL:
 * =========
 * Verstehe, dass Axon Framework "Convention over Configuration" nutzt.
 * Du schreibst nur die Business-Logik (Aggregates, Events, Commands),
 * und Axon kümmert sich um die Infrastruktur!
 */
@Configuration
public class AxonConfiguration {

    /*
     * Diese Klasse existiert nur für educational purposes und als Platzhalter
     * für zukünftige Custom Configurations.
     *
     * In einem echten Projekt würdest du diese Klasse nur erstellen,
     * wenn du wirklich Custom Beans brauchst!
     *
     * Siehe application.properties für alle verfügbaren Konfigurationen.
     */

    // ========================================
    // BEISPIEL 1: Custom Event Processor
    // ========================================
    // Auskommentiert, weil nicht benötigt in diesem Demo
    //
    // @Bean
    // public ConfigurerModule eventProcessingCustomizer() {
    //     return configurer -> configurer.eventProcessing()
    //         .registerTrackingEventProcessor("kunden-projektionen")
    //         .registerTrackingEventProcessor("vertrags-projektionen")
    //         .usingPooledStreamingEventProcessors();
    // }

    // ========================================
    // BEISPIEL 2: Snapshot Trigger
    // ========================================
    // Für Performance bei Aggregates mit vielen Events
    //
    // @Bean
    // public SnapshotTriggerDefinition snapshotTrigger(Snapshotter snapshotter) {
    //     return new EventCountSnapshotTriggerDefinition(snapshotter, 50);
    // }

    // ========================================
    // BEISPIEL 3: Custom Saga Configuration
    // ========================================
    // Für spezielle Saga-Anforderungen
    //
    // @Bean
    // public SagaConfiguration<VertragsBestellSaga> vertragsBestellSagaConfig(
    //     EventProcessingConfigurer configurer,
    //     SagaStore sagaStore
    // ) {
    //     return SagaConfigurer
    //         .forType(VertragsBestellSaga.class)
    //         .configureSagaStore(c -> sagaStore);
    // }
}

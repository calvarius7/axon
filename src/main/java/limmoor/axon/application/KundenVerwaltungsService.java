package limmoor.axon.application;

import limmoor.axon.domain.commands.KundeAdresseAendernCommand;
import limmoor.axon.domain.commands.KundeAnlegenCommand;
import limmoor.axon.domain.valueobjects.Adresse;
import limmoor.axon.domain.valueobjects.KundenId;
import limmoor.axon.query.projections.KundenProjektion;
import limmoor.axon.query.queries.FindeAlleKundenQuery;
import limmoor.axon.query.queries.FindeKundeQuery;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * Application Service für Kunden-Verwaltung.
 * <p>
 * DDD APPLICATION SERVICE:
 * Application Services orchestrieren Use Cases und delegieren an die Domain.
 * Sie sind die Schnittstelle zwischen Presentation Layer und Domain Layer.
 * <p>
 * AXON GATEWAYS:
 * <p>
 * 1. CommandGateway: Zum Senden von Commands
 *    - send(): Fire-and-forget (CompletableFuture<Void>)
 *    - sendAndWait(): Synchron warten auf Ergebnis
 * <p>
 * 2. QueryGateway: Zum Stellen von Queries
 *    - query(): Gibt CompletableFuture zurück
 *    - Ermöglicht Point-to-Point und Scatter-Gather Queries
 * <p>
 * WICHTIG: Application Services enthalten KEINE Business-Logik!
 * Business-Logik gehört in Aggregates (Write) oder Event Handlers (Read).
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class KundenVerwaltungsService {

    /**
     * AXON COMMAND GATEWAY:
     * Das CommandGateway ist der Einstiegspunkt für alle Commands.
     * Es routet Commands zum passenden Aggregate CommandHandler.
     */
    private final CommandGateway commandGateway;

    /**
     * AXON QUERY GATEWAY:
     * Das QueryGateway routet Queries zum passenden QueryHandler.
     */
    private final QueryGateway queryGateway;

    /**
     * Use Case: Neuen Kunden anlegen.
     * <p>
     * AXON: commandGateway.send() gibt CompletableFuture zurück.
     * Die Verarbeitung erfolgt asynchron.
     */
    public CompletableFuture<KundenId> kundeAnlegen(
            final String vorname,
            final String nachname,
            final String email,
            final Adresse adresse
    ) {
        final var kundenId = KundenId.neu();

        log.info("Application Service: Lege neuen Kunden an mit ID {}", kundenId.wert());

        final var command = new KundeAnlegenCommand(
            kundenId,
            vorname,
            nachname,
            email,
            adresse
        );

        // Command senden und KundenId zurückgeben
        return commandGateway.send(command)
            .thenApply(_ -> {
                log.info("Kunde erfolgreich angelegt: {}", kundenId.wert());
                return kundenId;
            });
    }

    /**
     * Use Case: Kundenadresse ändern.
     */
    public CompletableFuture<Void> adresseAendern(final KundenId kundenId, final Adresse neueAdresse) {
        log.info("Application Service: Ändere Adresse für Kunde {}", kundenId.wert());

        final var command = new KundeAdresseAendernCommand(
            kundenId,
            neueAdresse
        );

        return commandGateway.send(command);
    }

    /**
     * Use Case: Kunde abfragen.
     * <p>
     * AXON QUERY mit ResponseTypes:
     * queryGateway.query() benötigt:
     * 1. Das Query-Objekt
     * 2. ResponseTypes mit dem erwarteten Typ
     * <p>
     * ResponseTypes.optionalInstanceOf() für Optional<T>
     * ResponseTypes.multipleInstancesOf() für List<T>
     * ResponseTypes.instanceOf() für einzelne Instanz
     * <p>
     * Es gibt verschiedene Query-Typen:
     * - Point-to-Point (ein Handler)
     * - Scatter-Gather (mehrere Handler)
     * - Subscription Queries (reactive)
     */
    public CompletableFuture<Optional<KundenProjektion>> findeKunde(final KundenId kundenId) {
        log.info("Application Service: Finde Kunde {}", kundenId.wert());

        return queryGateway.query(
            new FindeKundeQuery(kundenId),
            ResponseTypes.optionalInstanceOf(KundenProjektion.class)
        );
    }

    /**
     * Use Case: Alle Kunden abfragen.
     */
    public CompletableFuture<List<KundenProjektion>> findeAlleKunden() {
        log.info("Application Service: Finde alle Kunden");

        return queryGateway.query(
            new FindeAlleKundenQuery(),
            ResponseTypes.multipleInstancesOf(KundenProjektion.class)
        );
    }
}

package limmoor.axon.application;

import limmoor.axon.domain.commands.VertragBeantragenCommand;
import limmoor.axon.domain.commands.VertragKuendigenCommand;
import limmoor.axon.domain.valueobjects.KundenId;
import limmoor.axon.domain.valueobjects.Produkttyp;
import limmoor.axon.domain.valueobjects.VertragsId;
import limmoor.axon.query.projections.VertragsProjektion;
import limmoor.axon.query.queries.FindeVertragQuery;
import limmoor.axon.query.queries.FindeVertraegeVonKundeQuery;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * Application Service für Vertrags-Verwaltung.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class VertragsVerwaltungsService {

    private final CommandGateway commandGateway;
    private final QueryGateway queryGateway;

    /**
     * Use Case: Vertrag beantragen.
     *
     * Dieser Use Case startet einen komplexen Geschäftsprozess:
     * 1. VertragBeantragenCommand → VertragsAggregate
     * 2. VertragBeantragtEvent → VertragsBestellSaga startet
     * 3. Saga orchestriert weitere Commands (Prüfung, Aktivierung)
     */
    public CompletableFuture<VertragsId> vertragBeantragen(
        KundenId kundenId,
        Produkttyp produkttyp
    ) {
        VertragsId vertragsId = VertragsId.neu();

        log.info("Application Service: Beantrage Vertrag {} für Kunde {} mit Produkt {}",
            vertragsId.wert(), kundenId.wert(), produkttyp);

        VertragBeantragenCommand command = new VertragBeantragenCommand(
            vertragsId,
            kundenId,
            produkttyp
        );

        return commandGateway.send(command)
            .thenApply(result -> {
                log.info("Vertrag erfolgreich beantragt: {}", vertragsId.wert());
                return vertragsId;
            });
    }

    /**
     * Use Case: Vertrag kündigen.
     */
    public CompletableFuture<Void> vertragKuendigen(
        VertragsId vertragsId,
        String kuendigungsgrund
    ) {
        log.info("Application Service: Kündige Vertrag {}", vertragsId.wert());

        VertragKuendigenCommand command = new VertragKuendigenCommand(
            vertragsId,
            LocalDate.now().plusMonths(3), // Kündigungsfrist 3 Monate
            kuendigungsgrund
        );

        return commandGateway.send(command);
    }

    /**
     * Use Case: Vertrag abfragen.
     */
    public CompletableFuture<Optional<VertragsProjektion>> findeVertrag(VertragsId vertragsId) {
        log.info("Application Service: Finde Vertrag {}", vertragsId.wert());

        return queryGateway.query(
            new FindeVertragQuery(vertragsId),
            ResponseTypes.optionalInstanceOf(VertragsProjektion.class)
        );
    }

    /**
     * Use Case: Alle Verträge eines Kunden abfragen.
     */
    public CompletableFuture<List<VertragsProjektion>> findeVertraegeVonKunde(KundenId kundenId) {
        log.info("Application Service: Finde Verträge für Kunde {}", kundenId.wert());

        return queryGateway.query(
            new FindeVertraegeVonKundeQuery(kundenId),
            ResponseTypes.multipleInstancesOf(VertragsProjektion.class)
        );
    }
}

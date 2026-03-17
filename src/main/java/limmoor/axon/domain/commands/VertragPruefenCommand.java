package limmoor.axon.domain.commands;

import limmoor.axon.domain.valueobjects.VertragsId;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

/**
 * Command zum Prüfen eines Vertrags (z.B. Bonitätsprüfung).
 */
public record VertragPruefenCommand(
    @TargetAggregateIdentifier
    VertragsId vertragsId,
    boolean pruefungErfolgreich
) {
    public VertragPruefenCommand {
        if (vertragsId == null) {
            throw new IllegalArgumentException("VertragsId darf nicht null sein");
        }
    }
}

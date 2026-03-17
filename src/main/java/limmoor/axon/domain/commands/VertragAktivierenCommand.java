package limmoor.axon.domain.commands;

import limmoor.axon.domain.valueobjects.VertragsId;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.time.LocalDate;

/**
 * Command zum Aktivieren eines geprüften Vertrags.
 */
public record VertragAktivierenCommand(
    @TargetAggregateIdentifier
    VertragsId vertragsId,
    LocalDate aktivierungsdatum
) {
    public VertragAktivierenCommand {
        if (vertragsId == null) {
            throw new IllegalArgumentException("VertragsId darf nicht null sein");
        }
        if (aktivierungsdatum == null) {
            throw new IllegalArgumentException("Aktivierungsdatum darf nicht null sein");
        }
    }
}

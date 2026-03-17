package limmoor.axon.domain.commands;

import limmoor.axon.domain.valueobjects.VertragsId;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.time.LocalDate;

/**
 * Command zum Kündigen eines Vertrags.
 */
public record VertragKuendigenCommand(
    @TargetAggregateIdentifier
    VertragsId vertragsId,
    LocalDate kuendigungsdatum,
    String kuendigungsgrund
) {
    public VertragKuendigenCommand {
        if (vertragsId == null) {
            throw new IllegalArgumentException("VertragsId darf nicht null sein");
        }
        if (kuendigungsdatum == null) {
            throw new IllegalArgumentException("Kündigungsdatum darf nicht null sein");
        }
    }
}

package limmoor.axon.domain.commands;

import limmoor.axon.domain.valueobjects.KundenId;
import limmoor.axon.domain.valueobjects.Produkttyp;
import limmoor.axon.domain.valueobjects.VertragsId;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

/**
 * Command zum Beantragen eines neuen Vertrags.
 */
public record VertragBeantragenCommand(
    @TargetAggregateIdentifier
    VertragsId vertragsId,
    KundenId kundenId,
    Produkttyp produkttyp
) {
    public VertragBeantragenCommand {
        if (vertragsId == null) {
            throw new IllegalArgumentException("VertragsId darf nicht null sein");
        }
        if (kundenId == null) {
            throw new IllegalArgumentException("KundenId darf nicht null sein");
        }
        if (produkttyp == null) {
            throw new IllegalArgumentException("Produkttyp darf nicht null sein");
        }
    }
}

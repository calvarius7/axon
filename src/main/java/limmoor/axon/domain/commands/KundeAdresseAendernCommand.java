package limmoor.axon.domain.commands;

import limmoor.axon.domain.valueobjects.Adresse;
import limmoor.axon.domain.valueobjects.KundenId;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

/**
 * Command zum Ändern der Kundenadresse.
 */
public record KundeAdresseAendernCommand(
    @TargetAggregateIdentifier
    KundenId kundenId,
    Adresse neueAdresse
) {
    public KundeAdresseAendernCommand {
        if (kundenId == null) {
            throw new IllegalArgumentException("KundenId darf nicht null sein");
        }
        if (neueAdresse == null) {
            throw new IllegalArgumentException("Neue Adresse darf nicht null sein");
        }
    }
}

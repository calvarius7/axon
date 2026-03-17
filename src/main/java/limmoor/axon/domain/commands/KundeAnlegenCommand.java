package limmoor.axon.domain.commands;

import limmoor.axon.domain.valueobjects.Adresse;
import limmoor.axon.domain.valueobjects.KundenId;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

/**
 * Command zum Anlegen eines neuen Kunden.
 * <p>
 * AXON: Commands repräsentieren die Absicht, eine Aktion durchzuführen.
 * Sie werden über den CommandGateway versendet und von @CommandHandler
 * Methoden im Aggregate verarbeitet. @TargetAggregateIdentifier kennzeichnet das Feld, das die ID des
 * Ziel-Aggregates enthält. Axon verwendet dies für das Routing.
 */
public record KundeAnlegenCommand(
    @TargetAggregateIdentifier
    KundenId kundenId,
    String vorname,
    String nachname,
    String email,
    Adresse adresse
) {
    public KundeAnlegenCommand {
        if (kundenId == null) {
            throw new IllegalArgumentException("KundenId darf nicht null sein");
        }
        if (vorname == null || vorname.isBlank()) {
            throw new IllegalArgumentException("Vorname darf nicht leer sein");
        }
        if (nachname == null || nachname.isBlank()) {
            throw new IllegalArgumentException("Nachname darf nicht leer sein");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("E-Mail darf nicht leer sein");
        }
        if (adresse == null) {
            throw new IllegalArgumentException("Adresse darf nicht null sein");
        }
    }
}

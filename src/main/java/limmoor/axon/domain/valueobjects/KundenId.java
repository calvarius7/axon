package limmoor.axon.domain.valueobjects;

import java.io.Serializable;
import java.util.UUID;

/**
 * Value Object für die Kunden-Identifikation.
 * <p>
 * AXON: Value Objects sollten immutable und Serializable sein,
 * da sie Teil von Commands und Events sind, die über den Event Bus
 * versendet und im Event Store gespeichert werden.
 */
public record KundenId(String wert) implements Serializable {

    public KundenId {
        if (wert == null || wert.isBlank()) {
            throw new IllegalArgumentException("KundenId darf nicht leer sein");
        }
    }

    public static KundenId neu() {
        return new KundenId(UUID.randomUUID().toString());
    }

    public static KundenId von(final String wert) {
        return new KundenId(wert);
    }
}

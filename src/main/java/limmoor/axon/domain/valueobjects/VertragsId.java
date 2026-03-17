package limmoor.axon.domain.valueobjects;

import java.io.Serializable;
import java.util.UUID;

/**
 * Value Object für die Vertrags-Identifikation.
 */
public record VertragsId(String wert) implements Serializable {

    public VertragsId {
        if (wert == null || wert.isBlank()) {
            throw new IllegalArgumentException("VertragsId darf nicht leer sein");
        }
    }

    public static VertragsId neu() {
        return new VertragsId(UUID.randomUUID().toString());
    }

    public static VertragsId von(final String wert) {
        return new VertragsId(wert);
    }
}

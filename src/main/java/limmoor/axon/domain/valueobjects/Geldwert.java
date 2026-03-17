package limmoor.axon.domain.valueobjects;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Currency;

/**
 * Value Object für Geldbeträge.
 * <p>
 * DDD: Geldbeträge sollten immer mit Währung gespeichert werden,
 * um Fehler bei Währungsumrechnungen zu vermeiden.
 */
public record Geldwert(
    BigDecimal betrag,
    Currency waehrung
) implements Serializable {

    public Geldwert {
        if (betrag == null) {
            throw new IllegalArgumentException("Betrag darf nicht null sein");
        }
        if (waehrung == null) {
            waehrung = Currency.getInstance("EUR");
        }
    }

    public static Geldwert euro(final BigDecimal betrag) {
        return new Geldwert(betrag, Currency.getInstance("EUR"));
    }

    public static Geldwert euro(final double betrag) {
        return new Geldwert(BigDecimal.valueOf(betrag), Currency.getInstance("EUR"));
    }
}

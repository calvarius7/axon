package limmoor.axon.domain.valueobjects;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Value Object für Internetgeschwindigkeit (Download/Upload in Mbit/s).
 */
public record Internetgeschwindigkeit(
    BigDecimal downloadMbits,
    BigDecimal uploadMbits
) implements Serializable {

    public Internetgeschwindigkeit {
        if (downloadMbits == null || downloadMbits.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Download-Geschwindigkeit muss größer als 0 sein");
        }
        if (uploadMbits == null || uploadMbits.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Upload-Geschwindigkeit muss größer als 0 sein");
        }
    }
}

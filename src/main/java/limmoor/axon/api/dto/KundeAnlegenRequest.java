package limmoor.axon.api.dto;

public record KundeAnlegenRequest(
        String vorname,
        String nachname,
        String email,
        String strasse,
        String hausnummer,
        String postleitzahl,
        String ort
) {}

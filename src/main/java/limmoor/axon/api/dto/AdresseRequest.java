package limmoor.axon.api.dto;

public record AdresseRequest(
        String strasse,
        String hausnummer,
        String postleitzahl,
        String ort
) {}


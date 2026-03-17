package limmoor.axon.api.dto;

public record KundenDto(
        String kundenId,
        String vorname,
        String nachname,
        String email
) {}

package limmoor.axon.api.dto;

import limmoor.axon.domain.valueobjects.Produkttyp;

public record VertragsDto(
        String vertragsId,
        String kundenId,
        Produkttyp produkttyp
) {}

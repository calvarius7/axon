package limmoor.axon.api.dto;

import limmoor.axon.domain.valueobjects.Produkttyp;

public record VertragBeantragenRequest(
        String kundenId,
        Produkttyp produkttyp
) {}

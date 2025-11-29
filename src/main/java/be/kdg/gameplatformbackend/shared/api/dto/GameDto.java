package be.kdg.gameplatformbackend.shared.api.dto;

import java.math.BigDecimal;
import java.util.UUID;



public record GameDto(
        UUID id,
        String name,
        String description,
        BigDecimal price,
        String url
) {
}

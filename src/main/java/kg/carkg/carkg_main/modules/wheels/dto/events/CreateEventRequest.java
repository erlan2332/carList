package kg.carkg.carkg_main.modules.wheels.dto.events;

import jakarta.validation.constraints.NotNull;
import kg.carkg.carkg_main.modules.wheels.domain.enums.EventType;

public record CreateEventRequest(
        @NotNull EventType type,
        String source
) {}

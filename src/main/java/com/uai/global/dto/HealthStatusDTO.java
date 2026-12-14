package com.uai.global.dto;

import java.time.LocalDateTime;

public record HealthStatusDTO(
        String status,
        String appName,
        String version,
        String database,
        LocalDateTime timestamp
) {
}

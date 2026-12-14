package com.uai.global.controller.api;

import com.uai.global.dto.HealthStatusDTO;
import java.sql.Connection;
import java.time.LocalDateTime;
import javax.sql.DataSource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * M15 - Endpoint de monitoreo basico (/api/health) usado por Render y equipo QA.
 */
@RestController
@RequestMapping("/api/health")
public class HealthApiController {

    private final DataSource dataSource;

    public HealthApiController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping
    public HealthStatusDTO health() {
        String dbProduct = "UNKNOWN";
        try (Connection conn = dataSource.getConnection()) {
            dbProduct = conn.getMetaData().getDatabaseProductName();
        } catch (Exception ex) {
            dbProduct = "ERROR: " + ex.getMessage();
        }
        return new HealthStatusDTO(
                "UP",
                "UAI Global",
                "0.1.0-SNAPSHOT",
                dbProduct,
                LocalDateTime.now()
        );
    }
}

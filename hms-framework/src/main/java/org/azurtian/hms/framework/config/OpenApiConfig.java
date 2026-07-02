package org.azurtian.hms.framework.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

/**
 * Registers shared OpenAPI metadata for the modular monolith APIs.
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Hotel Management System API",
                version = "v1",
                description = "Authentication, system administration, hotel operations, dashboard, and file exchange APIs.",
                contact = @Contact(name = "HMS Maintainers")
        ),
        servers = @Server(url = "/", description = "Current deployment origin")
)
public class OpenApiConfig {
}

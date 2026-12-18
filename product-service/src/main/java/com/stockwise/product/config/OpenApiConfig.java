
package com.stockwise.product.config;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "StockWise Product Service API",
        version = "1.0.0",
        description = """
            REST API documentation for StockWise Product Service.

            This service manages household product data,
            including product creation, retrieval, updates,
            and deletion.
            """,
        contact = @Contact(
            name = "StockWise Development Team"
        )
    ),
    servers = {
        @Server(
            url = "http://localhost:8081",
            description = "Local Development Server"
        )
    }
)
public class OpenApiConfig {
}

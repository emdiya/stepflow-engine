package com.kd.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "StepFlow Engine API",
                version = "1.0.0",
                description = "Workflow-driven APIs for StepFlow user operations. Use Swagger UI to inspect workflow steps and execute test requests.",
                contact = @Contact(name = "StepFlow"),
                license = @License(name = "Internal Use")
        ),
        tags = {
                @Tag(name = "Users", description = "User workflow execution APIs"),
                @Tag(name = "Auth", description = "Authentication workflow APIs"),
                @Tag(name = "Workflow Guide", description = "Workflow step inspection and test guidance")
        }
)
public class OpenApiConfig {
}

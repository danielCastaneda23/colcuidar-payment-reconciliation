package com.reconcilitation.reconcilitation.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

import com.google.genai.Client;
import com.reconcilitation.reconcilitation.model.interfaces.IScheduleExtraction;
import com.reconcilitation.reconcilitation.model.services.extraction.GeminiClient;
import com.reconcilitation.reconcilitation.model.services.extraction.GeminiExtractionService;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import jakarta.validation.constraints.NotBlank;

@Configuration
public class Config {

    @Bean
    public IScheduleExtraction statementExtractor(Gcp props) {
        // Get the gemini client through singleton pattern, passing the project name and
        // cloud location from the properties
        Client client = GeminiClient.getClient(props.projectName(), props.cloudLocation());
        return new GeminiExtractionService(client, props.model());
    }

    @Bean
    public OpenAPI reconciliationApi() {
        return new OpenAPI().info(new Info()
                .title("Colcuidar Payment Reconciliation API")
                .version("1.0")
                .description("Reconciles nursing assistant billing statements against the operations schedule."));
    }
}

@ConfigurationProperties(prefix = "gcp")
record Gcp(
        @NotBlank String projectName,
        @NotBlank String cloudLocation,
        @NotBlank String model) {
}

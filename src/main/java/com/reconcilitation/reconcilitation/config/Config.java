package com.reconcilitation.reconcilitation.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.google.genai.Client;
import com.reconcilitation.reconcilitation.model.interfaces.IReportExporter;
import com.reconcilitation.reconcilitation.model.interfaces.IScheduleExtraction;
import com.reconcilitation.reconcilitation.model.services.export.ExcelReportExporter;
import com.reconcilitation.reconcilitation.model.services.extraction.GeminiClient;
import com.reconcilitation.reconcilitation.model.services.extraction.GeminiExtractionService;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import jakarta.validation.constraints.NotBlank;

/**
 * Adapter Configuration class to create beans (Singleton objects) for the
 * application.
 * Config
 */
@Configuration
public class Config {

    /**
     * Bean decorator is used to create a singleton object of the class
     * This method creates a dependency injection for the GeminiExtractionService
     * class.
     * 
     * @param props Environment variables for GCP project name, cloud location, and
     *              model name.
     * @return An instance of GeminiExtractionService binded to IScheduleExtraction
     *         interface.
     */
    @Bean
    public IScheduleExtraction statementExtractor(Gcp props) throws Exception {
        // Get the gemini client through singleton pattern, passing the project name and
        // cloud location from the properties
        Client client = GeminiClient.getClient(props.projectName(), props.cloudLocation(), props.credentialsPath());
        return new GeminiExtractionService(client, props.model());
    }

    /**
     * Bean decorator is used to create a singleton object of the class
     * This method creates a dependency injection for the OpenAPI class for Swagger
     * documentation.
     * 
     * @return An instance of OpenAPI with API information.
     */
    @Bean
    public OpenAPI reconciliationApi() {
        return new OpenAPI().info(new Info()
                .title("Colcuidar Payment Reconciliation API")
                .version("1.0")
                .description("Reconciles nursing assistant billing statements against the operations schedule."));
    }

    /**
     * Bean decorator is used to create a singleton object of the class
     * This method creates a dependency injection for the ExcelReportExporter class.
     * 
     * @return An instance of ExcelReportExporter binded to IReportExporter
     *         interface.
     */
    @Bean
    public IReportExporter reportExporter() {
        return new ExcelReportExporter();
    }
}

/**
 * Gcp record class to hold GCP project configuration properties.
 * 
 * @param projectName   GCP project name
 * @param cloudLocation GCP cloud location
 * @param model         GCP model name
 */
@ConfigurationProperties(prefix = "gcp")
record Gcp(
        @NotBlank String projectName,
        @NotBlank String cloudLocation,
        @NotBlank String model,
        @NotBlank String credentialsPath) {
}

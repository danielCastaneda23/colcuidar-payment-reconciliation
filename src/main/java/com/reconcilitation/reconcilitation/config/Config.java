package com.reconcilitation.reconcilitation.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

import com.reconcilitation.reconcilitation.model.interfaces.IScheduleExtraction;
import com.reconcilitation.reconcilitation.model.services.extraction.GeminiExtractionService;

import jakarta.validation.constraints.NotBlank;

@Configuration
public class Config {

    @Bean
    public IScheduleExtraction statementExtractor(Gcp props) {
        return new GeminiExtractionService(props.projectName(), props.cloudLocation(), props.model());
    }
}

@ConfigurationProperties(prefix = "gcp")
record Gcp(
        @NotBlank String projectName,
        @NotBlank String cloudLocation,
        @NotBlank String model) {
}

package com.reconcilitation.reconcilitation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * 
 * ReconcilitationApplication main loop
 */
@ConfigurationPropertiesScan
@SpringBootApplication
public class ReconcilitationApplication {

	public static void main(String[] args) {
		SpringApplication.run(ReconcilitationApplication.class, args);
	}

}

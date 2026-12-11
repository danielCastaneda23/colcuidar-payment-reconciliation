package com.reconcilitation.reconcilitation.model.services.extraction;

import java.io.FileInputStream;
import java.io.InputStream;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.genai.Client;
import com.google.genai.types.HttpOptions;

/**
 * 
 * GeminiClient is a singleton class that provides a single instance of the
 * Gemini Client for interacting with the Gemini API.
 */
public class GeminiClient {

    private static GeminiClient instance;
    private final Client client;

    /**
     * Private constructor to prevent instantiation from outside the class.
     * 
     * @param projectName   the name of the project
     * @param cloudLocation the location of the cloud
     */
    private GeminiClient(String projectName, String cloudLocation, String credentialsPath) throws Exception {
        GoogleCredentials credentials;
        try (InputStream in = new FileInputStream(credentialsPath)) {
            credentials = GoogleCredentials.fromStream(in)
                    .createScoped("https://www.googleapis.com/auth/cloud-platform");
        }
        this.client = Client.builder()
                .credentials(credentials)
                .vertexAI(true)
                .project(projectName)
                .location(cloudLocation)
                .httpOptions(HttpOptions.builder().apiVersion("v1").build())
                .build();
    }

    /**
     * synchronized takes a look on every call, not only the first. So we avoid
     * multiple threads creating multiple instances of the client.
     * 
     * @param projectName   the name of the project
     * @param cloudLocation the location of the cloud
     * @return the singleton instance of the GeminiClient
     */
    public static synchronized Client getClient(String projectName, String cloudLocation, String credentialsPath) throws Exception {
        if (instance == null) {
            instance = new GeminiClient(projectName, cloudLocation, credentialsPath);
        }

        return instance.client;
    }

}

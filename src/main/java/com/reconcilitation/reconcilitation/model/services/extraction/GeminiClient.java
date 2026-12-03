package com.reconcilitation.reconcilitation.model.services.extraction;

import com.google.genai.Client;
import com.google.genai.types.HttpOptions;

public class GeminiClient {

    private static GeminiClient instance;
    private final Client client;

    // Private constructor to prevent instantiation from outside
    private GeminiClient(String projectName, String cloudLocation) {
        this.client = Client.builder()
                .vertexAI(true)
                .project(projectName)
                .location(cloudLocation)
                .httpOptions(HttpOptions.builder().apiVersion("v1").build())
                .build();
    }

    //synchronized takes a lock on every call, not only the first. So we avoid multiple threads creating multiple instances of the client.
    public static synchronized Client getClient(String projectName, String cloudLocation) {
        if (instance == null) {
            instance = new GeminiClient(projectName, cloudLocation);
        }

        return instance.client;
    }

}

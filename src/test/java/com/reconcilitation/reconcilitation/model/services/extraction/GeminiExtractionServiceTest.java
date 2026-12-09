package com.reconcilitation.reconcilitation.model.services.extraction;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.web.multipart.MultipartFile;

import com.google.genai.Client;

/**
 * GeminiExtractionServiceTest is a test class for the GeminiExtractionService.
 */
class GeminiExtractionServiceTest {

    //mock the Gemini client
    private final GeminiExtractionService service =
            new GeminiExtractionService(mock(Client.class), "testModel");

    @Test
    void returnsNoStatementsForNoFiles() {
        assertTrue(service.extractBillingStatement(List.of()).isEmpty());
    }

    /**
     * Test that when a MultipartFile throws an IOException when its bytes are accessed
     * @throws IOException
     */
    @Test
    void wrapsUnreadableFileError() throws IOException {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getBytes()).thenThrow(new IOException("unexpected error"));

        assertThrows(RuntimeException.class, () -> service.extractBillingStatement(List.of(file)));
    }
}

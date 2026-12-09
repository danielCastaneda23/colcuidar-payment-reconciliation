package com.reconcilitation.reconcilitation.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.reconcilitation.reconcilitation.controllers.mappers.ScheduleMapper;
import com.reconcilitation.reconcilitation.model.interfaces.IReconciliation;
import com.reconcilitation.reconcilitation.model.interfaces.IReportExporter;
import com.reconcilitation.reconcilitation.model.results.ReconciliationReport;


/**
 * Tests ScheduleController in isolation: the reconciliation and mapper are mocks,
 * so only the HTTP behaviour of the controller is checked.
 */
@WebMvcTest(ScheduleController.class)
class ScheduleControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @MockitoBean
        private ScheduleMapper mapper;

        @MockitoBean
        private IReconciliation reconciliation;

        @MockitoBean
        private IReportExporter exporter;

        /**
         * Mock MultipartFile representing a CSV file for testing purposes.
         * 
         * @return
         */
        private static MockMultipartFile csvFile() {
                String csv = "FECHA,B,C,D,E,TURNO,,AUX,I,J,CUMPLIDO,L,M,N,O,VALOR\n"
                                + "1/10/26,P,C,D,E,DIA,,PEREZ ANA,,,SI,,,,,95000\n";
                return new MockMultipartFile("file", "october.csv", "text/csv",
                                csv.getBytes(StandardCharsets.UTF_8));
        }

        /**
         * Mock MultipartFile representing a PDF statement file for testing purposes.
         * 
         * @return
         */
        private static MockMultipartFile statementFile() {
                return new MockMultipartFile("extractionFiles", "statement.pdf", "application/pdf",
                                new byte[] { 1 });
        }

        /**
         * Test method that the upload endpoint returns an Excel file when the
         * reconciliation process is successful.
         * 
         * @throws Exception
         */
        @Test
        void testuploadReturnsExcelFile() throws Exception {
                ReconciliationReport report = new ReconciliationReport(List.of(), List.of());
                byte[] excel = { 1, 2, 3 };
                // we mock the behavior of the reconciliation and exporter beans
                when(reconciliation.reconcile(any(InputStream.class), anyList())).thenReturn(report);
                // we mock the behavior of the exporter bean to return the expected excel file
                when(exporter.export(report)).thenReturn(excel);
                // we perform the request with csvFile and statementFile and expect the response
                // to be the excel file
                mockMvc.perform(multipart("/api/schedule/upload").file(csvFile()).file(statementFile()))
                                .andExpect(status().isOk())
                                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                                                "attachment; filename=\"revision-cuentas.xlsx\""))
                                .andExpect(content().bytes(excel));
        }

        /**
         * Test method that the upload endpoint returns a 500 status code when the
         * reconciliation process fails.
         * 
         * @throws Exception
         */
        @Test
        void testuploadReturns500() throws Exception {
                // mock the reconcile method behavior to throw a RuntimeException when called
                // with any InputStream and any List
                when(reconciliation.reconcile(any(InputStream.class), anyList()))
                                .thenThrow(new RuntimeException("failed to reconcile"));

                mockMvc.perform(multipart("/api/schedule/upload").file(csvFile()).file(statementFile()))
                                .andExpect(status().isInternalServerError());
        }

        /**
         * Test method that the upload endpoint returns a 400 status code when the
         * statements are missing.
         * 
         * @throws Exception
         */
        @Test
        void testuploadReturns400WhenStatementMiss() throws Exception {
                // we just send the csv file without any statement files, and expect a 400
                // status code
                mockMvc.perform(multipart("/api/schedule/upload").file(csvFile()))
                                .andExpect(status().isBadRequest());
        }
}

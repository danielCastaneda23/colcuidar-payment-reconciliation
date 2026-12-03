package com.reconcilitation.reconcilitation.model.interfaces;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.reconcilitation.reconcilitation.model.entities.BillingStatement;

/**
 * Interface for extracting schedule information from PDF documents.
 * IScheduleExtraction
 */
public interface IScheduleExtraction {

    /**
     * Extracts billing statements from a list of PDF documents.
     * @param pdfDocuments files from nursing assistants billing statements
     * @return List of BillingStatement objects extracted from the provided PDF documents.
     */
    List<BillingStatement> extractBillingStatement(List<MultipartFile> pdfDocuments);
}

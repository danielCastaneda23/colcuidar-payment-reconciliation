package com.reconcilitation.reconcilitation.model.interfaces;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.reconcilitation.reconcilitation.model.BillingStatement;

public interface IScheduleExtraction {

    void extractBillingStatement(List<MultipartFile> pdfDocuments);
}

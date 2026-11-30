package com.reconcilitation.reconcilitation.model.interfaces;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.reconcilitation.reconcilitation.model.entities.BillingStatement;

public interface IScheduleExtraction {

    BillingStatement extractBillingStatement(List<MultipartFile> pdfDocuments);
}

package com.israelmerlyn.cv_llm_lab.service;

import org.apache.pdfbox.Loader; // Importante para PDFBox 3.x
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class CvDocumentService {

    /**
     * Convierte el archivo subido a un String con el texto plano.
     */
    public String extractTextFromFile(MultipartFile file) throws IOException {
        String filename = file.getOriginalFilename();

        if (filename != null && filename.toLowerCase().endsWith(".pdf")) {
            return extractTextFromPdf(file);
        }

        // Por defecto, asumimos que es texto plano (.txt)
        return new String(file.getBytes());
    }

    private String extractTextFromPdf(MultipartFile file) throws IOException {
        // En PDFBox 3.x se usa Loader.loadPDF(...) pasando los bytes del archivo
        try (PDDocument document = Loader.loadPDF(file.getBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }
}
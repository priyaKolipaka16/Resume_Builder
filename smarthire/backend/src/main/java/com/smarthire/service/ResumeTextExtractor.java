package com.smarthire.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.IOException;

/** Extracts plain text from PDF and DOCX bytes. Output is treated as untrusted text by callers. */
@Component
public class ResumeTextExtractor {
    private static final int MAX_CHARS = 200_000;
    private static final int MAX_PDF_PAGES = 15;

    public String extract(byte[] data, String extension) throws IOException {
        String text;
        if ("pdf".equals(extension)) {
            try (PDDocument doc = Loader.loadPDF(data)) {
                if (doc.isEncrypted()) {
                    throw new IOException("encrypted pdf");
                }
                PDFTextStripper stripper = new PDFTextStripper();
                stripper.setEndPage(MAX_PDF_PAGES);
                text = stripper.getText(doc);
            }
        } else if ("docx".equals(extension)) {
            try (XWPFDocument doc = new XWPFDocument(new ByteArrayInputStream(data));
                 XWPFWordExtractor extractor = new XWPFWordExtractor(doc)) {
                text = extractor.getText();
            }
        } else {
            throw new IOException("unsupported extension");
        }
        return text.length() > MAX_CHARS ? text.substring(0, MAX_CHARS) : text;
    }
}

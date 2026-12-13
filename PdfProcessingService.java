package com.contractiq.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

@Service
public class PdfProcessingService {

    @Value("${contractiq.upload-dir}")
    private String uploadDir;

    public String saveFile(MultipartFile file) throws Exception {
        Path dir = Paths.get(uploadDir);
        if (!Files.exists(dir)) {
            Files.createDirectories(dir);
        }

        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        Path target = dir.resolve(fileName);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        return target.toString();
    }

    public List<String> extractTextByPage(String filePath) throws Exception {
        List<String> pages = new ArrayList<>();
        try (PDDocument document = Loader.loadPDF(new File(filePath))) {
            PDFTextStripper stripper = new PDFTextStripper();
            int totalPages = document.getNumberOfPages();

            for (int i = 1; i <= totalPages; i++) {
                stripper.setStartPage(i);
                stripper.setEndPage(i);
                String pageText = stripper.getText(document);
                if (pageText != null && !pageText.isBlank()) {
                    pages.add(pageText.trim());
                }
            }
        }
        return pages;
    }

    public List<String> chunkText(List<String> pages) {
        List<String> chunks = new ArrayList<>();
        int chunkSize = 800;

        for (String page : pages) {
            for (int i = 0; i < page.length(); i += chunkSize) {
                int end = Math.min(page.length(), i + chunkSize);
                chunks.add(page.substring(i, end));
            }
        }
        return chunks;
    }
}
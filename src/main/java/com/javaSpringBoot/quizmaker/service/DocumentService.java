package com.javaSpringBoot.quizmaker.service;

import java.io.IOException;
import java.util.Locale;

import com.javaSpringBoot.quizmaker.parser.DocxParser;
import com.javaSpringBoot.quizmaker.parser.PdfParser;
import com.javaSpringBoot.quizmaker.parser.TextParser;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class DocumentService {

    private final PdfParser pdfParser;
    private final DocxParser docxParser;
    private final TextParser textParser;

    public DocumentService(
            PdfParser pdfParser,
            DocxParser docxParser,
            TextParser textParser) {

        this.pdfParser = pdfParser;
        this.docxParser = docxParser;
        this.textParser = textParser;
    }

    public String processFile(MultipartFile file) throws IOException {

        String filename = file.getOriginalFilename();

        if (filename == null) {
            throw new IllegalArgumentException("File name is missing.");
        }

        String extension = getExtension(filename);

        return switch (extension) {

            case "pdf" -> pdfParser.extractText(file);

            case "docx" -> docxParser.extractText(file);

            case "txt" -> textParser.extractText(file);

            default -> throw new IllegalArgumentException(
                    "Unsupported file type: " + extension
            );
        };
    }

    private String getExtension(String filename) {

        int lastDot = filename.lastIndexOf('.');

        if (lastDot == -1) {
            return "";
        }

        return filename
                .substring(lastDot + 1)
                .toLowerCase(Locale.ROOT);
    }
}
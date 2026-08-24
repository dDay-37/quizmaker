package com.javaSpringBoot.quizmaker.parser;

import java.io.IOException;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class DocxParser {

    public String extractText(MultipartFile file) throws IOException {

        try (XWPFDocument document =
                     new XWPFDocument(file.getInputStream())) {

            StringBuilder text = new StringBuilder();

            // Extract normal paragraphs
            for (XWPFParagraph paragraph : document.getParagraphs()) {

                String paragraphText = paragraph.getText();

                if (paragraphText != null
                        && !paragraphText.isBlank()) {

                    text.append(paragraphText);
                    text.append(System.lineSeparator());
                }
            }

            // Extract tables
            for (XWPFTable table : document.getTables()) {

                for (XWPFTableRow row : table.getRows()) {

                    for (XWPFTableCell cell : row.getTableCells()) {

                        String cellText = cell.getText();

                        if (cellText != null
                                && !cellText.isBlank()) {

                            text.append(cellText);
                            text.append(System.lineSeparator());
                        }
                    }
                }
            }

            return text.toString().trim();
        }
    }
}
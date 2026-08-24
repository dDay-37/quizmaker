package com.javaSpringBoot.quizmaker.parser;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import com.javaSpringBoot.quizmaker.model.MCQ;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class CsvParser {

    public List<MCQ> parse(MultipartFile file)
            throws IOException, CsvValidationException {

        List<MCQ> questions = new ArrayList<>();

        try (
                Reader reader = new InputStreamReader(
                        file.getInputStream(),
                        StandardCharsets.UTF_8
                );

                CSVReader csvReader = new CSVReader(reader)
        ) {

            String[] row;

            // Skip header row
            csvReader.readNext();

            while ((row = csvReader.readNext()) != null) {

                if (row.length < 7) {
                    continue;
                }

                MCQ mcq = new MCQ(
                        row[0],
                        row[1],
                        row[2],
                        row[3],
                        row[4],
                        row[5],
                        row[6]
                );

                questions.add(mcq);
            }
        }

        return questions;
    }
}
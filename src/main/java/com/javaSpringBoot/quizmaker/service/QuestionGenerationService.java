package com.javaSpringBoot.quizmaker.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.javaSpringBoot.quizmaker.model.MCQ;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuestionGenerationService {

    private final GeminiService geminiService;
    private final ObjectMapper objectMapper;

    public QuestionGenerationService(
            GeminiService geminiService,
            ObjectMapper objectMapper) {

        this.geminiService = geminiService;
        this.objectMapper = objectMapper;
    }

    public List<MCQ> generateQuestions(
            String studyMaterial,
            int numberOfQuestions) throws Exception {

        String prompt = """
                You are an expert educational question generator.

                Generate exactly %d multiple-choice questions
                based ONLY on the study material provided below.

                STRICT RULES:

                1. Use ONLY information explicitly present in the
                   study material.
                2. Do NOT use general knowledge or outside information.
                3. Generate exactly %d questions.
                4. Each question must have exactly four options.
                5. There must be exactly one correct answer.
                6. The correctAnswer field must contain only:
                   A, B, C, or D.
                7. Include a short explanation for every question.
                8. Cover different parts of the study material as
                   evenly as reasonably possible.
                9. Mix the difficulty automatically.
                10. Do not repeat questions.
                11. Do not add information that cannot be supported
                    by the study material.

                IMPORTANT OUTPUT FORMAT:

                Return ONLY a valid JSON array.

                Do NOT use markdown.
                Do NOT use ```json.
                Do NOT include any introductory or concluding text.

                Each object must have exactly these fields:

                question
                optionA
                optionB
                optionC
                optionD
                correctAnswer
                explanation

                Example format:

                [
                  {
                    "question": "Example question?",
                    "optionA": "First option",
                    "optionB": "Second option",
                    "optionC": "Third option",
                    "optionD": "Fourth option",
                    "correctAnswer": "B",
                    "explanation": "Explanation based only on the study material."
                  }
                ]

                STUDY MATERIAL:

                %s
                """.formatted(
                numberOfQuestions,
                numberOfQuestions,
                studyMaterial
        );

        String geminiResponse =
                geminiService.generateText(prompt);

        String json =
                extractJsonArray(geminiResponse);

        return objectMapper.readValue(
                json,
                new TypeReference<List<MCQ>>() {}
        );
    }

    private String extractJsonArray(
            String response) {

        int start = response.indexOf('[');
        int end = response.lastIndexOf(']');

        if (start == -1 || end == -1 || end < start) {

            throw new IllegalArgumentException(
                    "Gemini did not return a valid JSON array."
            );
        }

        return response.substring(
                start,
                end + 1
        );
    }
}
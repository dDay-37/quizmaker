package com.javaSpringBoot.quizmaker.controller;

import com.javaSpringBoot.quizmaker.model.MCQ;
import com.javaSpringBoot.quizmaker.service.DocumentService;
import com.javaSpringBoot.quizmaker.service.GeminiService;
import com.javaSpringBoot.quizmaker.service.QuestionGenerationService;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/gemini")
public class GeminiController {

    private final GeminiService geminiService;
    private final QuestionGenerationService questionGenerationService;
    private final DocumentService documentService;

    public GeminiController(
            GeminiService geminiService,
            QuestionGenerationService questionGenerationService,
            DocumentService documentService) {

        this.geminiService = geminiService;
        this.questionGenerationService = questionGenerationService;
        this.documentService = documentService;
    }

    @GetMapping("/status")
    public String status() {

        if (geminiService.isConfigured()) {
            return "Gemini API key is configured.";
        }

        return "Gemini API key is NOT configured.";
    }

    @GetMapping("/test")
    public String testGemini() {

        try {

            return geminiService.generateText(
                    "Reply with exactly: Gemini connection successful."
            );

        } catch (Exception e) {

            return "Gemini request failed: "
                    + e.getMessage();
        }
    }

    @GetMapping("/generate-test")
    public List<MCQ> generateTestQuestions()
            throws Exception {

        String testMaterial = """
                The Free Model is a business model in which
                the core product is distributed for free to a
                large number of users.

                Premium products are then sold to a smaller
                subset of users who desire premium features.

                In the advertising model, users do not pay
                for the product or service. Instead, advertisers
                pay the organisation for access to its audience.
                """;

        return questionGenerationService.generateQuestions(
                testMaterial,
                3
        );
    }

    @PostMapping("/generate")
    public List<MCQ> generateQuestionsFromFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("numberOfQuestions") int numberOfQuestions)
            throws Exception {

        String studyMaterial =
                documentService.processFile(file);

        return questionGenerationService.generateQuestions(
                studyMaterial,
                numberOfQuestions
        );
    }
}
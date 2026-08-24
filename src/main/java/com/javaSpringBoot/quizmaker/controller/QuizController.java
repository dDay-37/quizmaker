package com.javaSpringBoot.quizmaker.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.javaSpringBoot.quizmaker.model.MCQ;
import com.javaSpringBoot.quizmaker.service.DocumentService;
import com.javaSpringBoot.quizmaker.service.QuestionGenerationService;
import com.javaSpringBoot.quizmaker.service.QuizService;

@Controller
public class QuizController {

    private final QuizService quizService;
    private final DocumentService documentService;
    private final QuestionGenerationService questionGenerationService;

    public QuizController(
            QuizService quizService,
            DocumentService documentService,
            QuestionGenerationService questionGenerationService) {

        this.quizService = quizService;
        this.documentService = documentService;
        this.questionGenerationService = questionGenerationService;
    }

    @GetMapping("/quiz")
    public String showQuizPage() {
        return "quiz";
    }

    @PostMapping("/quiz")
    public String uploadQuiz(
            @RequestParam("file") MultipartFile file,
            @RequestParam("numberOfQuestions") int numberOfQuestions,
            Model model) {

        try {

            if (file.isEmpty()) {
                throw new IllegalArgumentException(
                        "Please select a file."
                );
            }

            if (numberOfQuestions <= 0) {
                throw new IllegalArgumentException(
                        "Number of questions must be greater than zero."
                );
            }

            String studyMaterial =
                    documentService.processFile(file);

            if (studyMaterial == null
                    || studyMaterial.isBlank()) {

                throw new IllegalArgumentException(
                        "Could not extract any text from the uploaded file."
                );
            }

            List<MCQ> questions =
                    questionGenerationService.generateQuestions(
                            studyMaterial,
                            numberOfQuestions
                    );

            if (questions == null || questions.isEmpty()) {

                throw new IllegalStateException(
                        "No questions were generated."
                );
            }

            List<MCQ> quiz =
                    quizService.prepareQuiz(questions);

            model.addAttribute("questions", quiz);

            return "quiz";

        } catch (Exception e) {

            model.addAttribute(
                    "error",
                    "Could not generate quiz: " + e.getMessage()
            );

            return "quiz";
        }
    }
}
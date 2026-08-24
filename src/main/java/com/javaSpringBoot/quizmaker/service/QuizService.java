package com.javaSpringBoot.quizmaker.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.stereotype.Service;

import com.javaSpringBoot.quizmaker.model.MCQ;

@Service
public class QuizService {

    public List<MCQ> prepareQuiz(List<MCQ> questions) {

        List<MCQ> quizQuestions = new ArrayList<>(questions);

        Collections.shuffle(quizQuestions);

        return quizQuestions;
    }
}
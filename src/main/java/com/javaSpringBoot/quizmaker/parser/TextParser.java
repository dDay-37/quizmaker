package com.javaSpringBoot.quizmaker.parser;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class TextParser {

    public String extractText(MultipartFile file) throws IOException {

        return new String(
                file.getBytes(),
                StandardCharsets.UTF_8
        );
    }
}
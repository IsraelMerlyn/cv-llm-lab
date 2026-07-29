package com.israelmerlyn.cv_llm_lab.controller;

import com.israelmerlyn.cv_llm_lab.dto.CurriculumDTO;
import com.israelmerlyn.cv_llm_lab.service.CvDocumentService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/cv")
public class CvParserController {

    private final ChatClient chatClient;
    private final CvDocumentService cvDocumentService;

    public CvParserController(ChatClient.Builder chatClientBuilder, CvDocumentService cvDocumentService) {
        this.chatClient = chatClientBuilder.build();
        this.cvDocumentService = cvDocumentService;
    }

    // Endpoint anterior para texto plano
    @PostMapping("/parse-text")
    public CurriculumDTO parseCvText(@RequestBody String cvText) {
        return processWithAi(cvText);
    }

    // Nuevo endpoint para procesar archivos PDF o TXT
    @PostMapping("/parse-file")
    public CurriculumDTO parseCvFile(@RequestParam("file") MultipartFile file) throws IOException {
        // 1. Extraemos el texto del archivo subido
        String extractedText = cvDocumentService.extractTextFromFile(file);

        // 2. Lo enviamos a Ollama para que lo devuelva como DTO
        return processWithAi(extractedText);
    }

    private CurriculumDTO processWithAi(String text) {
        String systemPrompt = "Eres un sistema experto en reclutamiento IT. Tu tarea es extraer la información " +
                "clave del texto de un Curriculum Vitae de forma precisa y objetiva.";

        return this.chatClient.prompt()
                .system(systemPrompt)
                .user(userSpec -> userSpec.text("Analiza el siguiente CV y extrae los datos:\n\n{text}")
                        .param("text", text))
                .call()
                .entity(CurriculumDTO.class);
    }
}
package com.israelmerlyn.cv_llm_lab.controller;

import com.israelmerlyn.cv_llm_lab.dto.CurriculumDTO;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cv")
public class CvParserController {

    private final ChatClient chatClient;

    public CvParserController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    @PostMapping("/parse-text")
    public CurriculumDTO parseCvText(@RequestBody String cvText) {
        // System Prompt: Le asignamos un rol experto a la IA para mejorar la precisión
        String systemPrompt = "Eres un sistema experto en reclutamiento IT. Tu tarea es extraer la información " +
                "clave del texto de un Curriculum Vitae de forma precisa y objetiva.";

        return this.chatClient.prompt()
                .system(systemPrompt)
                .user(userSpec -> userSpec.text("Analiza el siguiente CV y extrae los datos:\n\n{text}")
                        .param("text", cvText))
                .call()
                // .entity() le instruye a Spring AI que fuerce/parsee la respuesta al DTO especificado
                .entity(CurriculumDTO.class);
    }
}
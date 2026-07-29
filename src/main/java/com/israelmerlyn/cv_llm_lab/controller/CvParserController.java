package com.israelmerlyn.cv_llm_lab.controller;

import com.israelmerlyn.cv_llm_lab.dto.CurriculumDTO;
import com.israelmerlyn.cv_llm_lab.entity.CvEntity;
import com.israelmerlyn.cv_llm_lab.repository.CvRepository;
import com.israelmerlyn.cv_llm_lab.service.CvDocumentService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/cv")
public class CvParserController {

    private final ChatClient chatClient;
    private final CvDocumentService cvDocumentService;
    private final CvRepository cvRepository; // 1. Declaramos la variable del repositorio

    // 2. Inyectamos CvRepository en el constructor
    public CvParserController(
            ChatClient.Builder chatClientBuilder,
            CvDocumentService cvDocumentService,
            CvRepository cvRepository) {
        this.chatClient = chatClientBuilder.build();
        this.cvDocumentService = cvDocumentService;
        this.cvRepository = cvRepository;
    }

    @PostMapping("/parse-text")
    public CurriculumDTO parseCvText(@RequestBody String cvText) {
        return processWithAi(cvText);
    }

    @PostMapping("/parse-file")
    public CvEntity parseCvFile(@RequestParam("file") MultipartFile file) throws IOException {
        // 1. Extraemos el texto crudo del archivo
        String rawText = cvDocumentService.extractTextFromFile(file);

        // 2. Le pedimos a Ollama el nombre del candidato para identificarlo rápido
        CurriculumDTO parsedDto = processWithAi(rawText);

        // 3. Creamos la entidad y la guardamos en BD
        CvEntity entity = new CvEntity(parsedDto.fullName(), rawText);

        // 4. Ahora sí reconoce 'cvRepository' para guardar y retornar la entidad con su ID
        return cvRepository.save(entity);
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
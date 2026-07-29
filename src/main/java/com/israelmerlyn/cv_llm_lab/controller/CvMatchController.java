package com.israelmerlyn.cv_llm_lab.controller;

import com.israelmerlyn.cv_llm_lab.dto.JobMatchRequest;
import com.israelmerlyn.cv_llm_lab.dto.JobMatchResponse;
import com.israelmerlyn.cv_llm_lab.entity.CvEntity;
import com.israelmerlyn.cv_llm_lab.repository.CvRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cv")
public class CvMatchController {

    private final ChatClient chatClient;
    private final CvRepository cvRepository;

    public CvMatchController(ChatClient.Builder chatClientBuilder, CvRepository cvRepository) {
        this.chatClient = chatClientBuilder.build();
        this.cvRepository = cvRepository;
    }

    @PostMapping("/{id}/match")
    public JobMatchResponse evaluateMatch(
            @PathVariable Long id,
            @RequestBody JobMatchRequest request) {

        // 1. Buscamos el CV en H2
        CvEntity cvEntity = cvRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No se encontró el CV con ID: " + id));

        // 2. System Prompt especializado en reclutamiento técnico
        String systemPrompt = """
            Eres un reclutador técnico senior y evaluador de arquitectura de software.
            Tu trabajo es comparar de forma imparcial y rigurosa el CV de un candidato contra los requisitos de una vacante.

            REGLAS DE EVALUACIÓN:
            1. Compara las tecnologías clave, años de experiencia y responsabilidades solicitadas contra las del CV.
            2. Si la vacante pide tecnologías indispensables que no están en el CV, agrégalas a 'gaps' y reduce el porcentaje.
            3. En 'verdict', asigna estricta y únicamente una de estas opciones: 'ALTAMENTE_RECOMENDADO', 'RECOMENDADO_CON_OBSERVACIONES' o 'NO_RECOMENDADO'.
            4. Sé justo pero exigente con el cálculo del 'matchPercentage' (0-100).
            """;

        String userPrompt = """
            VACANTE A EVALUAR:
            Título: {jobTitle}
            Descripción y Requisitos:
            {jobDescription}

            --- CV DEL CANDIDATO ---
            {cvText}
            --- FIN DEL CV ---

            Analiza la afinidad y genera el dictamen de compatibilidad.
            """;

        return this.chatClient.prompt()
                .system(systemPrompt)
                .user(userSpec -> userSpec.text(userPrompt)
                        .param("jobTitle", request.jobTitle())
                        .param("jobDescription", request.jobDescription())
                        .param("cvText", cvEntity.getRawText()))
                .call()
                .entity(JobMatchResponse.class);
    }
}
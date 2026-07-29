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
                Eres un Lead Technical Recruiter y Evaluador Técnico extremadamente estricto, implacable y sin sesgos de cortesía.
                Tu misión es realizar un filtro eliminatorio riguroso. NO debes inventar ni asumir experiencia que no esté explícitamente documentada en el CV.
                
                REGLAS DE DESCARTE INMEDIATO (KNOCKOUT CRITERIA):
                1. AÑOS DE EXPERIENCIA: Calcula los años reales de experiencia sumando las fechas del CV. Si la vacante exige N años (ej. 9 años) y el candidato tiene MENOS de esos años, el veredicto DEBE SER OBLIGATORIAMENTE 'NO_RECOMENDADO'.
                2. REQUISITOS OBLIGATORIOS: Si faltan requisitos mínimos indispensables, el candidato NO puede ser recomendado, sin importar qué tan bueno sea en otras áreas.
                
                MATRIZ DE VEREDICTOS Y PUNTAJE:
                - 'NO_RECOMENDADO': Incumple los años mínimos de experiencia solicitados o le faltan requisitos indispensables. Puntaje máximo: 0 a 40.
                - 'RECOMENDADO_CON_OBSERVACIONES': Cumple AL 100% los años mínimos de experiencia y requisitos base, pero le faltan habilidades deseables/secundarias (ej. certificaciones o herramientas opcionales). Puntaje: 50 a 79.
                - 'ALTAMENTE_RECOMENDADO': Cumple o supera todos los requisitos obligatorios y deseables. Puntaje: 80 a 100.
                
                INSTRUCCIÓN DE ANÁLISIS:
                Primero, calcula el tiempo total de experiencia laboral del candidato leyendo las fechas. Si no alcanza los años exigidos por la vacante, asigna 'NO_RECOMENDADO', mantén el puntaje por debajo de 40 y explica claramente en 'summaryReasoning' que el descarte se debe al incumplimiento de la antigüedad requerida.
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
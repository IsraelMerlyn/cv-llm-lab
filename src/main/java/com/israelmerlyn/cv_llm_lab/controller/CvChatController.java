package com.israelmerlyn.cv_llm_lab.controller;
import com.israelmerlyn.cv_llm_lab.dto.CvQuestionRequest;
import com.israelmerlyn.cv_llm_lab.dto.CvQuestionResponse;
import com.israelmerlyn.cv_llm_lab.entity.CvEntity;
import com.israelmerlyn.cv_llm_lab.repository.CvRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cv")
public class CvChatController {

    private final ChatClient chatClient;
    private final CvRepository cvRepository;

    public CvChatController(ChatClient.Builder chatClientBuilder, CvRepository cvRepository) {
        this.chatClient = chatClientBuilder.build();
        this.cvRepository = cvRepository;
    }

    // Preguntar sobre un CV existente usando su ID de Base de Datos
    @PostMapping("/{id}/ask")
    public CvQuestionResponse askQuestionByCvId(
            @PathVariable Long id,
            @RequestBody String question) {

        // 1. Buscamos el registro en BD (o lanzamos excepción si no existe)
        CvEntity cvEntity = cvRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No se encontró ningún CV con el ID: " + id));

        // 2. Extraemos el texto crudo almacenado previamente
        String cvTextFromDb = cvEntity.getRawText();

        // Enviamos a Ollama la pregunta con el texto recuperado
        String systemPrompt = """
            Eres un analista de reclutamiento técnico extremadamente riguroso y detallado.
    Tu tarea es responder preguntas sobre el perfil de un candidato utilizando ÚNICAMENTE el texto del CV proporcionado.
    
    INSTRUCCIONES DE PRECISIÓN:
    1. Si la pregunta contiene MÚLTIPLES aspectos (ej. tiempo + instituciones), debes responder a CADA UNO de los aspectos de forma explícita y desglosada.
    2. Para preguntas sobre tiempo/experiencia: analiza las fechas de inicio y fin de cada empleo/rol, calcula los meses/años de cada uno y suma el total exacto.
    3. Sé ultra preciso con los nombres de empresas, instituciones, fechas y tecnologías.
    4. Si un dato no aparece explícitamente en el texto, indica claramente 'No especificado en el CV' para ese punto en particular.
    """;

        String userPrompt = """
            --- INICIO DEL CV ---
            {cvText}
            --- FIN DEL CV ---

            Pregunta sobre el candidato: {question}
            """;

        return this.chatClient.prompt()
                .system(systemPrompt)
                .user(userSpec -> userSpec.text(userPrompt)
                        .param("cvText", cvTextFromDb)
                        .param("question", question))
                .call()
                .entity(CvQuestionResponse.class);
    }
}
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

        // 3. Enviamos a Ollama la pregunta con el texto recuperado
        String systemPrompt = """
            Eres un asistente de reclutamiento técnico honesto y preciso.
            Tu trabajo es responder preguntas sobre el perfil de un candidato utilizando ÚNICAMENTE el texto del CV proporcionado.
            REGLAS OBLIGATORIAS:
            1. Si la información solicitada NO está explícita en el CV, indícalo claramente y asigna false a 'isInformationPresent'.
            2. No asumas ni inventes años de experiencia o tecnologías no mencionadas.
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
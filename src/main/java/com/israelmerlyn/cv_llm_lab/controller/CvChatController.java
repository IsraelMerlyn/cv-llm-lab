package com.israelmerlyn.cv_llm_lab.controller;
import com.israelmerlyn.cv_llm_lab.dto.CvQuestionRequest;
import com.israelmerlyn.cv_llm_lab.dto.CvQuestionResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cv")
public class CvChatController {

    private final ChatClient chatClient;

    public CvChatController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    @PostMapping("/ask")
    public CvQuestionResponse askQuestionAboutCv(@RequestBody CvQuestionRequest request) {
        // System Prompt: Le marcamos límites estrictos para evitar alucinaciones.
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
                        .param("cvText", request.cvText())
                        .param("question", request.question()))
                .call()
                // Convertimos la respuesta directamente a nuestro DTO con evidencia
                .entity(CvQuestionResponse.class);
    }
}
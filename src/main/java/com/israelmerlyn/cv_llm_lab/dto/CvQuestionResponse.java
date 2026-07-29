package com.israelmerlyn.cv_llm_lab.dto;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import java.util.List;
public record CvQuestionResponse(
        @JsonPropertyDescription("Respuesta clara y directa a la pregunta formulada")
        String answer,

        @JsonPropertyDescription("Citas directas o fragmentos del CV que justifican la respuesta")
        List<String> evidenceFromCv,

        @JsonPropertyDescription("Indicador si la respuesta se pudo determinar con certeza en el CV (true/false)")
        Boolean isInformationPresent
) {
}

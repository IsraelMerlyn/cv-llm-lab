package com.israelmerlyn.cv_llm_lab.dto;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import java.util.List;
public record JobMatchResponse(@JsonPropertyDescription("Porcentaje estimado de compatibilidad técnica entre el CV y la vacante (0 a 100)")
                               Integer matchPercentage,

                               @JsonPropertyDescription("Veredicto final: ALTAMENTE_RECOMENDADO, RECOMENDADO_CON_OBSERVACIONES, o NO_RECOMENDADO")
                               String verdict,

                               @JsonPropertyDescription("Lista de tecnologías y competencias que coinciden con la vacante")
                               List<String> strengths,

                               @JsonPropertyDescription("Lista de tecnologías o requisitos solicitados en la vacante que el candidato NO posee o no menciona")
                               List<String> gaps,

                               @JsonPropertyDescription("Justificación ejecutiva de 2 a 3 oraciones sobre el resultado de la evaluación")
                               String summaryReasoning) {
}

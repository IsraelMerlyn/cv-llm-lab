package com.israelmerlyn.cv_llm_lab.dto;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import java.util.List;

public record CurriculumDTO(
        @JsonPropertyDescription("Nombre completo del candidato")
        String fullName,

        @JsonPropertyDescription("Correo electrónico de contacto")
        String email,

        @JsonPropertyDescription("Número de teléfono de contacto")
        String phone,

        @JsonPropertyDescription("Años estimados de experiencia profesional total")
        Integer yearsOfExperience,

        @JsonPropertyDescription("Lista de tecnologías, lenguajes de programación y herramientas que domina")
        List<String> skills,

        @JsonPropertyDescription("Un resumen profesional ejecutivo de 2 a 3 oraciones")
        String summary
) {}
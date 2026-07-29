package com.israelmerlyn.cv_llm_lab.dto;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import java.util.List;
public record CvQuestionRequest(String cvText,
                                String question) {
}

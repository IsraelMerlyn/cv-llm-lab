package com.israelmerlyn.cv_llm_lab.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "curriculums")
public class CvEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String candidateName;

    // Usamos columnDefinition TEXT porque un CV completo supera los 255 caracteres por defecto de VARCHAR
    @Column(columnDefinition = "TEXT")
    private String rawText;

    private LocalDateTime createdAt;

    public CvEntity() {}

    public CvEntity(String candidateName, String rawText) {
        this.candidateName = candidateName;
        this.rawText = rawText;
        this.createdAt = LocalDateTime.now();
    }

    // Getters y Setters
    public Long getId() { return id; }
    public String getCandidateName() { return candidateName; }
    public String getRawText() { return rawText; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
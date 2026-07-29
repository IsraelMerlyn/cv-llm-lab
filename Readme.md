# 📄 cv-llm-lab | Evaluador de CVs y Vacantes con Spring AI y LLM Local

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.2-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Spring AI](https://img.shields.io/badge/Spring%20AI-1.0.0--M5-blue.svg)](https://spring.io/projects/spring-ai)
[![Ollama](https://img.shields.io/badge/Ollama-gemma4%3Ae2b-black.svg)](https://ollama.com/)

Un microservicio backend desarrollado con **Spring Boot 3** y **Spring AI** para la ingesta, análisis contextual y evaluación estricta de compatibilidad de Curriculum Vitaes (CVs) frente a descripciones de puestos de trabajo, utilizando un modelo de lenguaje local (**Ollama / Gemma**).

---

## 🛠️ Arquitectura y Tecnologías

El sistema implementa una arquitectura desacoplada para optimizar el consumo de tokens y el tráfico de red:

```text
 [ Client (Postman) ] ──▶ Multipart PDF / TXT
                             │
                             ▼
               [ Apache PDFBox 3.x ] (Extracción de texto)
                             │
                             ▼
              [ H2 Database (JPA) ] (Persistencia por ID)
                             │
                             ▼
          [ Spring AI + Ollama (gemma4:e2b) ] ──▶ Respuestas JSON Estructuradas
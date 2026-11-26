# Dá um Up — Backend API

API REST desenvolvida em **Java 25** com **Spring Boot 3** e **PostgreSQL** para o aplicativo de produtividade, organização diária e bem-estar **Dá um Up**.

---

## Tecnologias Utilizadas
- **Linguagem:** Java 25 (LTS)
- **Framework:** Spring Boot 3.4.5 (Spring Web, Spring Data JPA, Bean Validation)
- **Banco de Dados:** PostgreSQL
- **Utilitários:** Lombok 1.18.38
- **Documentação:** Springdoc OpenAPI 2.8.5 (Swagger UI)
- **Build & Dependências:** Maven (com Maven Wrapper incluído — não exige Maven instalado globalmente)

---

## Arquitetura do Projeto
```text
src/main/java/br/com/daumup/backend/
├── config/          # Configurações globais (CORS e Web)
├── controller/      # Endpoints REST da API (/api/v1/...)
├── domain/
│   ├── dto/         # Objetos de entrada (Request) e saída (Response)
│   └── model/       # Entidades JPA mapeadas para o PostgreSQL
├── exception/       # Tratamento global de erros e exceções customizadas
├── repository/      # Interfaces Spring Data JPA
└── service/         # Regras de negócio, validações e cálculos de streaks
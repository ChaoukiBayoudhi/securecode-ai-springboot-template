# SecureCode AI — Spring Boot 4.2.0 & Java 25 LTS Starter Template

Starter template for **Université SESAME (ING5-SE 2026–2027)** Final Exam: **SecureCode AI – Intelligent Multi-Agent Secure Code Review and Automated Vulnerability Remediation Platform**.

## Stack
- **Java:** 25 LTS
- **Spring Boot:** 4.2.0 (Spring Web, Spring Security, Validation)
- **Workflow Automation:** `n8n` (`workflows/n8n_securecode_pipeline.json`)
- **Vector Store (RAG):** Qdrant (`rag_corpus/owasp_cwe_nist_seed.json`)
- **Isolated Sandbox:** Docker Sandboxes (`--network=none`, `--cap-drop=ALL`, `--read-only`, non-root)

## Quickstart
```bash
mvn test
mvn spring-boot:run
```

Or with Docker Compose:
```bash
docker compose up --build
```

## Student Roadmap (`TODO(student)`)
1. Integrate Tree-sitter Java/Python/JS bindings or Semgrep/SpotBugs CLI in `SastAstService`.
2. Add Smile/Weka/ONNX ML vulnerability prioritization in `MlRiskPrioritizerService`.
3. Connect `SecurityRagService` to Qdrant vector search with OWASP/CWE/NIST embeddings.
4. Connect `MultiAgentOrchestratorService` to Spring AI / Ollama / Groq with structured outputs.
5. Enable live Docker/gVisor/Firecracker execution in `IsolatedSandboxService`.

# SecureCode AI — Spring Boot Starter Template

<p align="center">
  <strong>Université SESAME · ING5-SE · Academic Year 2026–2027</strong><br>
  Secure Software Development &amp; Agentic Application Security<br>
  Instructor: <strong>Chaouki Bayoudhi</strong>
</p>

<p align="center">
  <img alt="Java 25" src="https://img.shields.io/badge/Java-25%20LTS-ED8B00?logo=openjdk&logoColor=white">
  <img alt="Spring Boot 4.2.0" src="https://img.shields.io/badge/Spring%20Boot-4.2.0-6DB33F?logo=springboot&logoColor=white">
  <img alt="Spring Security" src="https://img.shields.io/badge/Spring%20Security-7.2.0-6DB33F?logo=springsecurity&logoColor=white">
  <img alt="Maven" src="https://img.shields.io/badge/Maven-3.6.3%2B-C71A36?logo=apachemaven&logoColor=white">
  <img alt="License academic starter" src="https://img.shields.io/badge/use-ING5--SE%20exam%20starter-0B3C5D">
</p>

<p align="center">
  Official <strong>Java 25 / Spring Boot 4.2.0</strong> scaffold for the final exam project
  <em>SecureCode AI: Intelligent Multi-Agent Secure Code Review and Automated Vulnerability Remediation Platform</em>.
</p>

> This repository is a **starter**, not a finished exam solution. It exposes a validated REST API and stub services for SAST, ML ranking, RAG citations, and sandbox checks. Patch generation and the five-agent loop are still yours to implement.

---

## Table of contents

- [Choose your stack](#choose-your-stack)
- [What the exam requires](#what-the-exam-requires)
- [What this starter already does](#what-this-starter-already-does)
- [Architecture](#architecture)
- [Repository layout](#repository-layout)
- [Prerequisites](#prerequisites)
- [Quickstart](#quickstart)
- [API](#api)
- [Sample vulnerable program](#sample-vulnerable-program)
- [n8n workflow](#n8n-workflow)
- [Security RAG seed](#security-rag-seed)
- [Student roadmap](#student-roadmap)
- [Hardening notes for this scaffold](#hardening-notes-for-this-scaffold)
- [References](#references)

---

## Choose your stack

Pick **one** starter. All three target the same SecureCode AI exam.

| Stack | Repository | Default port |
| --- | --- | --- |
| FastAPI | [SecureCode_AI_Starter_Template](https://github.com/ChaoukiBayoudhi/SecureCode_AI_Starter_Template) | `8000` |
| Django | [securecode-ai-django-template](https://github.com/ChaoukiBayoudhi/securecode-ai-django-template) | `8000` |
| **Spring Boot** (this repo) | [securecode-ai-springboot-template](https://github.com/ChaoukiBayoudhi/securecode-ai-springboot-template) | `8080` |

---

## What the exam requires

SecureCode AI must accept **Python**, **Java**, or **JavaScript** source and run a closed loop:

1. **Multi-agent AI** — Understanding, Investigator, RAG Remediation, Test Generator, Independent Validator
2. **Security RAG** — grounded retrieval from OWASP, CWE, and NIST SSDF
3. **Workflow automation** — n8n, Activepieces, Node-RED, or Kestra
4. **Isolated sandbox** — Docker Sandboxes, gVisor, Firecracker, Kata, or rootless Podman
5. **Independent validation** — functional, security (PoC), regression, and adversarial tests

A single-pass LLM wrapper is not enough. Every proposed patch must be verified with evidence.

---

## What this starter already does

| Pillar | Starter behavior | Your job |
| --- | --- | --- |
| Web API | `GET /api/v1/health` and `POST /api/v1/analyze` with Jakarta Validation | AuthN/Z beyond the starter filter chain, uploads, dashboard |
| SAST | Line scan for `executeQuery`, `cursor.execute`, `os.system`, `Runtime.getRuntime().exec`, `innerHTML`, `eval` | Tree-sitter + Semgrep / SpotBugs / PMD / ESLint |
| ML ranking | Heuristic score from severity + reachability | Trained Smile / Weka / ONNX model + Precision / Recall / F1 |
| RAG | In-memory seed citations filtered by CWE | Qdrant embeddings; the JSON file under `rag_corpus/` is **not loaded yet** |
| Agents | **Not implemented** — analyze returns findings, scores, citations, and one sandbox result | Five-agent closed loop with patch diffs and bounded retries |
| Sandbox | Hardened `docker run` argument list; validation is a **string check** | Live container execution of four test suites |
| Workflow | Importable n8n JSON | Point it at port `8080` and this API’s JSON field names |
| Reports | `TraceableReport` JSON | SARIF + PDF + UI |

JSON field names follow Java records and are **camelCase** (`projectName`, `sourceCode`, `cweId`). The Python starters use snake_case. Keep that in mind if you reuse n8n payloads.

---

## Architecture

```mermaid
flowchart LR
    Dev[Developer submission] --> API[Spring Boot /api/v1/analyze]
    API --> SAST[SastAstService]
    API --> ML[MlRiskPrioritizerService]
    API --> RAG[SecurityRagService]
    API --> SBX[IsolatedSandboxService]
    SAST --> Report[TraceableReport JSON]
    ML --> Report
    RAG --> Report
    SBX --> Report
    N8N[n8n workflow] -.->|update URL and payload| API
```

Status values currently emitted:

- `CLEAN_NO_FINDINGS` — analyzer returned no hits
- `VERIFIED_BY_SANDBOX` — dry-run check found no watched sinks
- `REQUIRES_REMEDIATION` — findings exist and the dry-run still sees a sink

Unlike the FastAPI and Django starters, this service does **not** rewrite code yet. A Java SQL-injection sample will typically return `REQUIRES_REMEDIATION` because `executeQuery(` is still present.

---

## Repository layout

```text
securecode-ai-springboot-template/
├── pom.xml
├── Dockerfile                          # Temurin 25 multi-stage build
├── docker-compose.yml                  # API :8080 + Qdrant + n8n
├── src/main/java/tn/sesame/securecode/
│   ├── SecureCodeApplication.java
│   ├── config/SecurityConfig.java
│   ├── controller/AnalyzeController.java
│   ├── model/Dtos.java
│   └── service/
│       ├── SastAstService.java
│       ├── MlRiskPrioritizerService.java
│       ├── SecurityRagService.java
│       └── IsolatedSandboxService.java
├── src/main/resources/application.properties
├── src/test/java/tn/sesame/securecode/SecureCodeApplicationTests.java
├── samples/UserController.java
├── rag_corpus/owasp_cwe_nist_seed.json
├── workflows/n8n_securecode_pipeline.json
└── .gitignore
```

---

## Prerequisites

- JDK **25** (LTS). Spring Boot 4.2.0 accepts Java 17–27; this project sets `java.version` to 25.
- Maven 3.6.3 or later (3.9.x recommended)
- Optional: Docker + Docker Compose

Maven coordinates:

- Parent: `org.springframework.boot:spring-boot-starter-parent:4.2.0`
- Artifact: `tn.sesame:securecode-ai:1.0.0`
- Starters: `web`, `security`, `validation`, `test`

Confirm the toolchain:

```bash
java -version
mvn -version
```

---

## Quickstart

```bash
git clone https://github.com/ChaoukiBayoudhi/securecode-ai-springboot-template.git
cd securecode-ai-springboot-template

mvn test
mvn spring-boot:run
```

Health check:

```bash
curl -s http://127.0.0.1:8080/api/v1/health
```

Expected body (key order may vary):

```json
{"status":"ok","framework":"Spring Boot 4.2.0","java":"25"}
```

On first start, Spring Security also prints a generated development password for HTTP Basic. `/api/v1/health` and `/api/v1/analyze` stay public in this starter.

Full stack:

```bash
docker compose up --build
```

| Service | URL |
| --- | --- |
| Spring Boot API | http://localhost:8080 |
| Qdrant | http://localhost:6333 |
| n8n | http://localhost:5678 |

The image build uses Eclipse Temurin 25. The runtime container drops to UID `10001`.

Optional environment variables read by `application.properties`:

- `N8N_WEBHOOK_HMAC_SECRET` (default `change-me-hmac-secret`)
- `SANDBOX_RUNTIME` (default `docker`)

---

## API

### `GET /api/v1/health`

Public liveness probe.

### `POST /api/v1/analyze`

`CodeSubmission` requires non-blank `projectName`, `language`, `filename`, and `sourceCode`.

```bash
curl -s http://127.0.0.1:8080/api/v1/analyze \
  -H "Content-Type: application/json" \
  -d '{
    "projectName": "java-lab",
    "language": "java",
    "filename": "UserController.java",
    "sourceCode": "stmt.executeQuery(\"SELECT * FROM users WHERE u=\" + u);"
  }'
```

The report includes `scanId`, `findings`, `riskScores`, `citations`, `validations`, and `status`. For this Java sample the starter currently returns `REQUIRES_REMEDIATION`, because it detects CWE-89 and does not rewrite the source yet.

`SecurityConfig` currently:

- disables CSRF
- permits `/api/v1/health` and `/api/v1/analyze`
- requires authentication for every other route
- enables HTTP Basic

---

## Sample vulnerable program

`samples/UserController.java` concatenates a username into `executeQuery`. The starter analyzer should report **CWE-89**.

Add Python and JavaScript fixtures before the exam demo — this zip currently ships only the Java sample.

---

## n8n workflow

Import `workflows/n8n_securecode_pipeline.json`.

The starter workflow still points at:

```text
http://localhost:8000/api/v1/analyze/
```

That URL belongs to the Python starters. For this service, change it to:

```text
http://localhost:8080/api/v1/analyze
```

or, on the Compose network:

```text
http://springboot-api:8080/api/v1/analyze
```

Also rewrite the n8n body to camelCase (`projectName`, `sourceCode`, …) and add HMAC verification. `application.properties` already reserves `securecode.n8n.hmac-secret`.

---

## Security RAG seed

Two copies of the knowledge exist today:

1. **In code** — `SecurityRagService` holds three in-memory citations (CWE-89, CWE-78, CWE-79).
2. **On disk** — `rag_corpus/owasp_cwe_nist_seed.json` contains the same three notes, but no Java class reads that file yet.

Your RAG task is to load the corpus, move it into Qdrant, and return citations from vector search rather than from the hard-coded list.

---

## Student roadmap

Search the tree for `TODO(student)`.

1. **Real SAST/AST** — replace the line scanner with Tree-sitter and language engines (SpotBugs/PMD for Java, plus Python and JavaScript support).
2. **ML model** — train a classifier and report Precision, Recall, and F1. The current score is `0.55 * severity + 0.45 * reachability`.
3. **Qdrant RAG** — load `rag_corpus/`, embed documents, retrieve by CWE/language, cite source IDs.
4. **Agent loop** — add Understanding, Investigator, Remediation, Test Generator, and Independent Validator. Produce a unified diff. Retry at most 3 times.
5. **Live sandbox** — execute tests with `--network=none`, `--cap-drop=ALL`, `--security-opt=no-new-privileges`, `--read-only`, resource limits, and a non-root user. Honor `SANDBOX_RUNTIME`.
6. **API hardening** — JWT or session auth, RBAC, request size limits, safer CORS/CSRF policy, audit logs.
7. **n8n** — fix host, port, and JSON fields; verify HMAC; add the verified/unverified branch.
8. **Evidence** — SARIF, PDF, and a small UI.

---

## Hardening notes for this scaffold

These are intentional teaching gaps:

- `/api/v1/analyze` is `permitAll` and CSRF is disabled.
- Analyze accepts raw source with no size cap beyond container memory.
- Sandbox validation only checks for `os.system(`, `eval(`, or `executeQuery(`.
- Compose mounts `/var/run/docker.sock`.
- HMAC and sandbox runtime properties are declared but unused by the controller.
- The Docker build runs `mvn -DskipTests package`. Run `mvn test` yourself before every demo.

---

## References

- [Spring Boot 4.2.0](https://spring.io/blog/2026/11/19/spring-boot-4-2-0-available-now/)
- [Spring Boot system requirements](https://docs.spring.io/spring-boot/system-requirements.html)
- [OWASP Top 10](https://owasp.org/Top10/) and [OWASP ASVS](https://owasp.org/www-project-application-security-verification-standard/)
- [MITRE CWE](https://cwe.mitre.org/)
- [NIST SP 800-218 SSDF](https://csrc.nist.gov/pubs/sp/800/218/final)
- [OWASP GenAI Security Project](https://genai.owasp.org/)
- [n8n docs](https://docs.n8n.io/) · [Qdrant](https://qdrant.tech/documentation/)

---

<p align="center">
  Université SESAME · Department of Computer Science &amp; Software Engineering · Tunis<br>
  ING5-SE 2026–2027 · SecureCode AI · Chaouki Bayoudhi
</p>

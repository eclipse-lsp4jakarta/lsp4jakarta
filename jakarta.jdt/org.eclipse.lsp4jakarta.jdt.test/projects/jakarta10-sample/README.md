# Jakarta EE 10 Sample

A single-module Maven project that uses Jakarta EE **10** API dependencies. Created to test [LSP4Jakarta](https://github.com/eclipse/lsp4jakarta) support for Jakarta EE 10.

---

## Project Structure

```
jakarta10-sample/
├── pom.xml
└── src/main/java/io/openliberty/sample/jakarta/
    ├── el/              ← ExpressionEvaluatorEE10.java      (EL 5.0)
    ├── faces/           ← ProductNameValidator.java         (Faces 4.0)
    ├── interceptor/     ← LoggingInterceptorEE10.java       (Interceptor 2.1)
    ├── jsonp/           ← ManualJsonMappingToPojo.java      (JSON-P 2.1 + JSON-B 3.0)
    ├── langmodel/       ← LangModelInspector.java           (Lang Model 4.0)
    ├── mail/            ← MailSender.java                   (Mail 2.1)
    ├── persistence/     ← Product.java, ProductRepository.java (Persistence 3.1 + Validation 3.0 + Annotation 2.1)
    ├── rest/            ← RestApplication.java, ProductResource.java (REST 3.1 + CDI 4.0 + Validation 3.0)
    ├── servlet/         ← SampleServlet.java                (Servlet 6.0)
    └── websocket/       ← ChatEndpoint.java                 (WebSocket 2.1)
```

---

## Jakarta EE 10 Version Details

> **Key change:** Requires Java SE 11 minimum. CDI made a core component of the platform. Deprecated APIs from earlier specs removed.

| Artifact | Version | Maven Coordinates |
|---|---|---|
| Jakarta Servlet API | `6.0.0` | `jakarta.servlet:jakarta.servlet-api:6.0.0` |
| Jakarta Mail API | `2.1.3` | `jakarta.mail:jakarta.mail-api:2.1.3` |
| Jakarta WebSocket API | `2.1.1` | `jakarta.websocket:jakarta.websocket-api:2.1.1` |
| Jakarta WebSocket Client API | `2.1.1` | `jakarta.websocket:jakarta.websocket-client-api:2.1.1` |
| Jakarta Persistence API | `3.1.0` | `jakarta.persistence:jakarta.persistence-api:3.1.0` |
| Jakarta Annotation API | `2.1.1` | `jakarta.annotation:jakarta.annotation-api:2.1.1` |
| Jakarta Faces API | `4.0.1` | `jakarta.faces:jakarta.faces-api:4.0.1` |
| Jakarta Bean Validation API | `3.0.2` | `jakarta.validation:jakarta.validation-api:3.0.2` |
| Jakarta REST (JAX-RS) API | `3.1.0` | `jakarta.ws.rs:jakarta.ws.rs-api:3.1.0` |
| Jakarta CDI API | `4.0.1` | `jakarta.enterprise:jakarta.enterprise.cdi-api:4.0.1` |
| Jakarta EL API | `5.0.1` | `jakarta.el:jakarta.el-api:5.0.1` |
| Jakarta Interceptor API | `2.1.0` | `jakarta.interceptor:jakarta.interceptor-api:2.1.0` |
| Jakarta CDI Lang Model | `4.0.1` | `jakarta.enterprise:jakarta.enterprise.lang-model:4.0.1` |
| Jakarta JSON Processing API | `2.1.0` | `jakarta.json:jakarta.json-api:2.1.0` |
| Jakarta JSON Binding API | `3.0.0` | `jakarta.json.bind:jakarta.json.bind-api:3.0.0` |

- **Servlet 6.0** — Removed deprecated APIs; adds new `HttpServletRequest`/`HttpServletResponse` methods.
- **Mail 2.1** — Jakarta Mail API aligned with EE 10.
- **WebSocket 2.1** — Core API (`Session`, `@OnOpen`, ...) is provided by the `jakarta.websocket-client-api` artifact; the server API (`@ServerEndpoint`) by `jakarta.websocket-api`.
- **Persistence 3.1** — Added `UUID` as a basic type, new `@IdClass` improvements, new JPQL functions (`CEILING`, `FLOOR`, `ROUND`, `EXP`, `LN`, `POWER`, `SIGN`).
- **Annotation 2.1** — Common lifecycle annotations (`@PostConstruct`, `@PreDestroy`, `@Resource`) updated for EE 10 compatibility.
- **Faces 4.0** — Removed deprecated APIs and aligned with CDI.
- **Bean Validation 3.0** — Aligned with EE 10; improved integration with CDI and Jakarta Persistence.
- **REST (JAX-RS) 3.1** — Better CDI alignment, `SeBootstrap` API for embedded use, improved multipart support.
- **CDI 4.0** — Introduced CDI Lite for build-time compatible extensions. Refined bean discovery and scope handling.
- **EL 5.0** — Expression Language aligned with EE 10.
- **Interceptor 2.1** — Interceptor API aligned with EE 10.
- **CDI Lang Model 4.0** — Introduced in EE 10 for CDI build-compatible extensions.
- **JSON-P 2.1 / JSON-B 3.0** — JSON Processing and JSON Binding aligned with EE 10.

---

## Dependency Overview

All dependencies are declared with `scope: provided` — they are expected to be supplied by the application server at runtime and are available on the compile classpath for LSP4Jakarta to analyze.

---

## Prerequisites

| Tool | Minimum Version |
|---|---|
| Java | 11+ |
| Maven | 3.8+ |

---

## Build

```bash
cd jakarta10-sample
mvn compile
```

```bash
# Resolve and list all dependencies
mvn dependency:tree
```

---

## Purpose

This project is used to verify that **LSP4Jakarta** correctly resolves and provides diagnostics, code completions, and hover information for Jakarta EE 10 APIs.

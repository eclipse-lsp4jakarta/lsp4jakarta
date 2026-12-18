# Jakarta EE 11 Sample

A Maven project that uses **only Jakarta EE 11** API dependencies. It is used to test [LSP4Jakarta](https://github.com/eclipse-lsp4jakarta/lsp4jakarta) support for Jakarta EE 11.

## Project Structure

```
jakarta11-sample/
├── pom.xml
└── src/main/java/io/openliberty/sample/jakarta/
    ├── servlet/
    │   ├── SampleServlet.java        ← Servlet 6.1 + Dependency Injection 2.0.1
    │   └── GreetingService.java
    ├── persistence/
    │   ├── Product.java              ← Persistence 3.2 + Bean Validation 3.1
    │   └── ProductRepository.java    ← Persistence 3.2 + Annotations 3.0 + CDI 4.1
    └── rest/
        ├── RestApplication.java      ← REST 4.0
        └── ProductResource.java      ← REST 4.0 + CDI 4.1 + Bean Validation 3.1 + Dependency Injection 2.0.1
```

## Dependencies (all `provided` scope)

| Specification | Version | Maven Coordinates |
|---|---|---|
| Servlet | 6.1.0 | `jakarta.servlet:jakarta.servlet-api:6.1.0` |
| Persistence | 3.2.0 | `jakarta.persistence:jakarta.persistence-api:3.2.0` |
| Bean Validation | 3.1.0 | `jakarta.validation:jakarta.validation-api:3.1.0` |
| REST | 4.0.0 | `jakarta.ws.rs:jakarta.ws.rs-api:4.0.0` |
| CDI | 4.1.0 | `jakarta.enterprise:jakarta.enterprise.cdi-api:4.1.0` |
| Annotations | 3.0.0 | `jakarta.annotation:jakarta.annotation-api:3.0.0` |
| Dependency Injection | 2.0.1 | `jakarta.inject:jakarta.inject-api:2.0.1` |

## Prerequisites

Java 21+ and Maven 3.8+.

## Build

```bash
cd jakarta11-sample
mvn compile
```

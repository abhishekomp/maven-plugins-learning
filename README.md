# Maven Plugins — Learning Path

A hands-on, fully runnable path that teaches the Maven plugins used in real-world Java
projects, **one concept at a time**, using a tiny Pizza theme. Built to make the
`boost-system-test` build (and most enterprise Maven builds) readable to you.

## Start Here

👉 **[LEARNING_PATH.md](LEARNING_PATH.md)**

## Reference Material

- **[GLOSSARY.md](GLOSSARY.md)** — definitions of every term & plugin (with phase references)
- **[INTERVIEW_QA.md](INTERVIEW_QA.md)** — 30 interview questions & concise answers

## Phases at a Glance

| Phase | Concept | Run |
|---|---|---|
| 0 | Lifecycle & POM anatomy | `mvn package` |
| 1 | compiler + surefire (unit tests) | `mvn test` |
| 2 | shade (executable uber-jar) | `mvn package` + `java -jar` |
| 3 | multi-module + parent POM + BOM | `mvn install` |
| 4 | resource filtering + test-jar | `mvn install` |
| 5 | surefire vs failsafe | `mvn verify` |
| 6 | openapi-generator + build-helper | `mvn test` |
| 7 | CI-friendly versions + flatten | `mvn install` |
| 8 | enforcer + jacoco (quality gates) | `mvn verify` |
| 9 | reading the real boost-system-test reactor | (reading) |

## Prerequisites

- Java 21+ (`java -version`)
- Maven 3.9+ (`mvn -version`)

## Verify all phases build

```bash
( cd phase0-lifecycle-and-pom        && mvn -q clean package )
( cd phase1-compiler-and-surefire    && mvn -q clean test )
( cd phase2-executable-jar           && mvn -q clean package && java -jar target/phase2-executable-jar-1.0.0.jar )
( cd phase3-multimodule-and-bom      && mvn -q clean install )
( cd phase4-resources-and-testjar    && mvn -q clean install )
( cd phase5-integration-tests        && mvn -q clean verify )
( cd phase6-codegen                  && mvn -q clean test )
( cd phase7-ci-versions-flatten      && mvn -q clean install )
( cd phase8-quality-gates            && mvn -q clean verify )
```

## A Note for the Learner

Each phase ends with a **"break it on purpose"** exercise. Do them — understanding *why*
a build fails is the skill that separates people who *use* Maven from people who
*understand* it. Keep this folder as a public portfolio repo; it's strong interview material.


# Learning Path: Maven Plugins for Real Projects

## What This Learning Path Is About

When you join a Java team, the **build** is the first thing you must understand: how code
becomes a tested, packaged, publishable artifact. That is Maven's job, and Maven does it
through **plugins** bound to **lifecycle phases**.

This path teaches the plugins you will actually meet in industry, **one at a time**, each as
a small, **runnable** Pizza project you can build, inspect, and break on purpose.

| You will learn to | Plugin(s) |
|---|---|
| Understand the build lifecycle & POM | (none — defaults) |
| Compile and unit-test | compiler, **surefire** |
| Build a runnable jar | **shade** |
| Structure many modules & share versions | parent POM, dependencyManagement, **BOM** |
| Filter resources & share test code | resources, **jar (test-jar)** |
| Run integration tests separately | **failsafe** |
| Generate code from a spec | **openapi-generator**, **build-helper** |
| Version a whole repo from one place | **flatten** (CI-friendly versions) |
| Enforce quality automatically | **enforcer**, **jacoco** |

---

## Why This Matters (and why these plugins)

These are the exact plugins used by the real `boost-system-test` project (91 modules).
Phase 9 sends you back into that repo to read it fluently. Everything here is **transferable**:
the same plugins appear in most Java shops, so this doubles as interview preparation.

---

## How to Use This Path

- **Do the phases in order.** Each adds exactly one new concept on top of the last.
- Every phase is a **complete, runnable Maven project** — read, run, then do the
  **"break it on purpose"** step. Understanding the *failure* is where real learning happens.
- Read the **pom.xml comments** — they explain every tag. The poms are part of the lesson.

---

## Prerequisites

| Tool | Check |
|---|---|
| Java 21+ | `java -version` |
| Maven 3.9+ | `mvn -version` |

No Docker required.

---

## The Phases

| Phase | Folder | Concept | Run it with |
|---|---|---|---|
| 0 | `phase0-lifecycle-and-pom/` | Lifecycle, phases, POM anatomy | `mvn package` |
| 1 | `phase1-compiler-and-surefire/` | compiler + surefire (unit tests) | `mvn test` |
| 2 | `phase2-executable-jar/` | shade (runnable uber-jar) | `mvn package` then `java -jar ...` |
| 3 | `phase3-multimodule-and-bom/` | reactor, parent POM, dependencyManagement, BOM | `mvn install` |
| 4 | `phase4-resources-and-testjar/` | resource filtering + test-jar | `mvn install` |
| 5 | `phase5-integration-tests/` | surefire vs failsafe | `mvn verify` |
| 6 | `phase6-codegen/` | openapi-generator + build-helper | `mvn test` |
| 7 | `phase7-ci-versions-flatten/` | `${revision}` + flatten | `mvn install` |
| 8 | `phase8-quality-gates/` | enforcer + jacoco | `mvn verify` |
| 9 | `phase9-reading-real-reactor/` | read the real boost-system-test build | (reading) |

👉 **Start at [phase0-lifecycle-and-pom/README.md](phase0-lifecycle-and-pom/README.md).**

---

## Reference Material (use alongside the phases)

- **[GLOSSARY.md](GLOSSARY.md)** — quick definitions of every term and plugin, with the phase
  where each is demonstrated. Skim it before interviews.
- **[INTERVIEW_QA.md](INTERVIEW_QA.md)** — 30 likely interview questions with short,
  say-it-out-loud answers, distilled from these phases.

---

## The Mental Model to Hold Onto

> A plugin does nothing by itself. It contributes **goals**. Each goal **binds** to a
> **phase**. Running a phase runs every goal bound to it (and all earlier phases).

Once that clicks, every plugin — no matter how scary its config looks — is just
*"run goal X during phase Y, with these options."* That's the whole game.


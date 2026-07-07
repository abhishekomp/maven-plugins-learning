# Phase 5: Unit vs Integration Tests (surefire vs failsafe)

## Goal

By the end of this phase you will be able to:
- Explain **why** Maven separates unit tests from integration tests
- Configure **maven-failsafe-plugin** and understand its `integration-test` + `verify` goals
- Use the **naming conventions** that route a test to surefire (`*Test`) vs failsafe (`*IT`)
- Know why failsafe **defers** failure to the `verify` phase

This is the single most important testing pattern in real Maven projects — and the exact
split `boost-system-test` uses (surefire skipped, failsafe runs the Cucumber tests).

---

## The Idea

| | surefire | failsafe |
|---|---|---|
| Runs | **unit** tests | **integration** tests |
| Phase | `test` | `integration-test` (+ `verify`) |
| Naming | `*Test`, `Test*`, `*Tests` | `*IT`, `IT*`, `*ITCase` |
| Speed | fast, isolated | slow, real I/O (DB, server, Docker) |
| On failure | fails immediately in `test` | records failure, **fails at `verify`** |

**Why two plugins?** If integration tests ran in the `test` phase, every `mvn package`
would be slow and could fail on environment issues. By moving them to
`integration-test`/`verify`, a quick `mvn package` stays fast, while CI runs `mvn verify`
to get full coverage. The deferred-failure design lets a teardown step
(`post-integration-test`) run **before** the build is failed.

---

## The Lifecycle, Expanded

```
test ─────────────── surefire:test            (OvenServiceTest)
       ...
integration-test ──── failsafe:integration-test (OvenServiceIT runs here)
post-integration-test (teardown could run here even if IT failed)
verify ───────────── failsafe:verify           (now the build fails IF the IT failed)
```

---

## Step 1: `mvn test` runs ONLY the unit test

```bash
cd phase5-integration-tests
mvn clean test
```
You will see `OvenServiceTest` run (`Tests run: 1`) — and **NOT** `OvenServiceIT`.
The integration test was skipped because the `integration-test` phase wasn't reached.

## Step 2: `mvn verify` runs BOTH

```bash
mvn clean verify
```
Now you see surefire run the unit test in the `test` phase, then failsafe run the
integration test in the `integration-test` phase, then the `verify` goal confirm results.
Two separate reports are written:
- `target/surefire-reports/`  (unit)
- `target/failsafe-reports/`  (integration)

## Step 3: Prove the naming convention matters

Rename `OvenServiceIT` to `OvenServiceIntegrationTest` and run `mvn verify`. Now it runs in
the **`test`** phase (surefire), because `*Test` is a surefire pattern — the opposite of
what you want. Rename it back to `*IT`. **The suffix literally decides which plugin runs
your test.**

## Step 4: See the deferred failure

Make the IT fail (change the expected value), then run `mvn verify`. Notice the build
keeps going through `integration-test`, and only reports `BUILD FAILURE` at the **`verify`**
goal. That gap is where cleanup hooks run in real projects. Revert the change.

---

## How boost-system-test uses this

In the real root `pom.xml`:
```xml
<plugin>
    <artifactId>maven-surefire-plugin</artifactId>
    <configuration><skipTests>true</skipTests></configuration>   <!-- skip unit phase -->
</plugin>
<plugin>
    <artifactId>maven-failsafe-plugin</artifactId>
    <!-- runs the Cucumber *Runner integration tests, bound to integration-test/verify -->
</plugin>
```
They skip surefire entirely (their suite is integration-style) and do all the work in
failsafe — including parallel vs sequential executions and an AspectJ java-agent. Same
plugin you just configured, just more options.

---

## What You Now Know

- **surefire = unit (`test` phase)**, **failsafe = integration (`integration-test`/`verify`)**
- The `*Test` vs `*IT` **naming convention** routes a test to the right plugin
- `mvn test` is fast (unit only); `mvn verify` runs everything (CI uses this)
- Failsafe **defers failure to `verify`** so teardown can run first

---

## One Question to Think About

> Many `*-gen` modules generate Java from a spec into `target/generated-sources`. How does
> that generated code get **compiled** as part of the build, and what plugin makes Maven
> treat a non-standard folder as a source root?

That is **Phase 6: code generation + build-helper** — and it ties straight back to the
OpenAPI client path you already did.

👉 [Move to Phase 6](../phase6-codegen/README.md)


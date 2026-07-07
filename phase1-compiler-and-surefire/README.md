# Phase 1: Compiler & Surefire (Unit Tests)

## Goal

By the end of this phase you will be able to:
- Declare and **pin the version** of the compiler and surefire plugins (and know why)
- Understand **dependency scopes** (`test` vs `compile`)
- Write and run **JUnit 5 unit tests** that surefire executes in the `test` phase
- Know surefire's **naming conventions** for finding tests

New idea this phase: take the two plugins Phase 0 used invisibly and **own them explicitly**.

---

## Step 1: Read the pom.xml

Open `pom.xml` and notice three things:

1. **A test-scoped dependency:**
   ```xml
   <dependency>
       <groupId>org.junit.jupiter</groupId>
       <artifactId>junit-jupiter</artifactId>
       <version>5.10.3</version>
       <scope>test</scope>   <!-- only on the test classpath -->
   </dependency>
   ```
   `scope=test` means JUnit is available to your tests but is **not** bundled into the
   production jar. Common scopes:

   | Scope | Available at | Bundled in jar? | Example |
   |---|---|---|---|
   | `compile` (default) | everywhere | yes | your real libraries |
   | `test` | test compile/run only | no | JUnit, Mockito |
   | `provided` | compile, but supplied at runtime by the container | no | Servlet API |
   | `runtime` | run only, not compile | yes | a JDBC driver |

2. **The compiler plugin** is declared with an explicit `<version>`. You don't strictly
   need to declare it, but pinning the version makes the build **reproducible** on every
   machine and CI agent.

3. **The surefire plugin** with `<trimStackTrace>false</trimStackTrace>` so failures show
   full detail.

---

## Step 2: Run the tests

```bash
cd phase1-compiler-and-surefire
mvn test
```

You should see:
```
Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Surefire found `PriceCalculatorTest` (because it ends in `*Test`), ran its 3 `@Test`
methods, and reported the result. The full report is written to `target/surefire-reports/`.

---

## Step 3: Make a test fail — see surefire's job

In `PriceCalculatorTest.java`, change one assertion to something wrong:
```java
assertEquals(999.0, calculator.priceFor(0));
```
Run `mvn test` again. The build now **FAILS** with `BUILD FAILURE`, and because we set
`trimStackTrace=false`, you get the exact expected-vs-actual diff.

**This is surefire's core value:** broken code stops the build. Revert your change.

---

## Step 4: Understand the naming conventions

Surefire runs a class only if its name matches one of these by default:
`*Test`, `Test*`, `*Tests`, `*TestCase`. Rename `PriceCalculatorTest` to
`PriceCalculatorChecks` and run `mvn test` — **0 tests run**, because the name no longer
matches. (This naming rule becomes important in Phase 5, where we deliberately use a
*different* suffix so a *different* plugin picks the tests up.) Rename it back.

---

## Step 5: Skipping tests

Two ways teams skip tests temporarily:
```bash
mvn package -DskipTests        # compiles tests but does NOT run them
mvn package -Dmaven.test.skip=true   # does not even compile tests
```
Knowing the difference is a common interview detail.

---

## What You Now Know

- How to declare & version the compiler and surefire plugins (reproducible builds)
- Dependency **scopes**, especially `test`
- Surefire runs unit tests in the `test` phase and fails the build on errors
- Surefire's **naming conventions** decide which classes are tests
- `-DskipTests` vs `-Dmaven.test.skip=true`

---

## One Question to Think About

> A unit test is fast and isolated. But what about a *slow* test that starts a server or
> hits a database — should that really run in the `test` phase and block every `mvn package`?
> Most teams say no, and run those in a **separate** phase with a **different** plugin.

That separation is **Phase 5 (surefire vs failsafe)**. First, Phases 2–4 cover packaging
and multi-module structure.

👉 [Move to Phase 2](../phase2-executable-jar/README.md)


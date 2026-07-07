# Phase 9: Reading the Real Reactor (boost-system-test)

## Goal

No new project here — this is the **capstone**. You will open the real
`boost-system-test` repo and map **every plugin** back to the phase where you learned it.
By the end you can read any enterprise Maven build with confidence.

> Path to the real repo: `/Users/kjss920/code/boost/boost-system-test`

---

## Step 1: Recognise the 3 POM layers (Phase 3)

Open the root `pom.xml`. Find:

```xml
<parent>
    <groupId>com.az.ip.dmdp.parent.pom</groupId>
    <artifactId>library-pom</artifactId>     <!-- COMPANY parent (external) -->
    <version>2.8.67</version>
</parent>
...
<artifactId>systemtest</artifactId>
<packaging>pom</packaging>                    <!-- this is itself a PARENT -->
<modules> ... 91 modules ... </modules>       <!-- the REACTOR -->
```

Layers: **company parent → project root → each module**. Exactly Phase 3, just bigger.

---

## Step 2: CI-friendly versions (Phase 7)

```xml
<version>${revision}${changelist}</version>
<properties>
    <revision>0</revision>
    <changelist>-SNAPSHOT</changelist>
</properties>
```
Locally it's `0-SNAPSHOT`; CI passes `-Drevision=<release>`. The **flatten** plugin that
rewrites this is inherited from the company parent. → Phase 7.

---

## Step 3: dependencyManagement + BOM imports (Phase 3)

In the root `<dependencyManagement>` find the **BOM imports**:
```xml
<dependency>
    <groupId>software.amazon.awssdk</groupId>
    <artifactId>bom</artifactId>
    <type>pom</type>
    <scope>import</scope>
</dependency>
```
(AWS SDK BOM, OpenTelemetry BOM.) Same mechanism as the Jackson BOM you imported. → Phase 3.

---

## Step 4: surefire vs failsafe (Phase 5)

In the root build:
```xml
<plugin>
    <artifactId>maven-surefire-plugin</artifactId>
    <configuration><skipTests>true</skipTests></configuration>   <!-- skip UNIT phase -->
</plugin>
<plugin>
    <artifactId>maven-failsafe-plugin</artifactId>
    <!-- bound to integration-test/verify; runs the Cucumber *Runner tests -->
</plugin>
```
They skip surefire and do everything in failsafe (parallel + sequential executions, plus an
AspectJ java-agent on the `argLine`). → Phase 5. Open
`systemtest-cucumber-datachangerecord/pom.xml` to see the parallel/sequential executions in
detail.

---

## Step 5: Code generation + build-helper (Phase 6)

Open `systemtest-api-study-gen/pom.xml`:
```xml
<plugin>
    <artifactId>openapi-generator-maven-plugin</artifactId>
    <dependencies>
        <dependency>...:study-api:${study-api.version}</dependency>  <!-- spec artifact -->
    </dependencies>
    <configuration><inputSpec>study-api-${study-api.version}.yaml</inputSpec></configuration>
</plugin>
```
Generates the client into `target/generated-sources`. → Phase 6. (Compare with
`systemtest-api-studypod-gen/pom.xml`, which uses a **local** `openapi.yaml` instead.)

---

## Step 6: Executable jar + resource handling (Phases 2 & 4)

Open `systemtest-runner/pom.xml`:
```xml
<plugin><artifactId>maven-shade-plugin</artifactId>     <!-- the uber-jar, mainClass=TestRunner -->
<plugin><artifactId>truezip-maven-plugin</artifactId>   <!-- moves resources out of the jar -->
```
And the root `jar_runner_include` profile uses **maven-resources-plugin** (`copy-resources`)
and **maven-jar-plugin** (`test-jar`). → Phases 2 and 4.

---

## Step 7: The rest (recognise, don't sweat)

| Plugin in the repo | You learned the category in | Notes |
|---|---|---|
| `maven-cucumber-reporting` | (reporting) | builds the HTML test report in `verify` |
| `go-offline-maven-plugin` | (CI tooling) | pre-fetch deps for offline/cached CI |
| AspectJ weaver on failsafe `argLine` | (test instrumentation) | attaches test artifacts |
| Sonar properties | Phase 8 (quality) | static analysis dashboard |

---

## Your Self-Test

Without looking, explain each of these out loud. If you can, you've finished the path:

1. Why does `mvn package` build a jar with no plugin config? *(Phase 0)*
2. `scope=test` vs `compile`? *(Phase 1)*
3. Why can't you `java -jar` a plain jar, and what fixes it? *(Phase 2)*
4. What does `dependencyManagement` do, and a BOM import? *(Phase 3)*
5. How do two modules share **test** code? *(Phase 4)*
6. surefire vs failsafe, and the `*Test` vs `*IT` rule? *(Phase 5)*
7. Why does generated code need build-helper? *(Phase 6)*
8. What is `${revision}` and why is flatten required? *(Phase 7)*
9. Name two quality gates and what they fail on. *(Phase 8)*

---

## What You Now Know

You can open an unfamiliar enterprise Maven build and, plugin by plugin, explain **what it
does and which phase it runs in**. That is exactly the skill interviewers probe when they
ask "walk me through your build." You earned it by building each piece yourself.

🎉 **Path complete.** Keep these mini-projects in a public repo — they're portfolio gold.


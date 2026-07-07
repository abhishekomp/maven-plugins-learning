# Phase 8: Quality Gates (enforcer + jacoco)

## Goal

By the end of this phase you will be able to:
- Use **maven-enforcer-plugin** to fail the build on bad environments / banned dependencies
- Use **jacoco-maven-plugin** to measure test coverage and **fail below a threshold**
- Recognise the wider family of quality plugins teams use

These are "quality gates": automated rules that stop problems in **CI**, not production.

---

## Plugin 1: enforcer — environment & dependency rules

Open `pom.xml`. The enforcer's `enforce` goal runs in the **`validate`** phase (the very
first one) and checks rules:

```xml
<requireMavenVersion><version>[3.6.3,)</version></requireMavenVersion>
<requireJavaVersion><version>[21,)</version></requireJavaVersion>
<bannedDependencies>
    <excludes>
        <exclude>commons-collections:commons-collections</exclude>
    </excludes>
</bannedDependencies>
```
If anyone builds with Java 17, or adds the banned library, the build fails **before**
compiling. Other popular rules: `dependencyConvergence` (no conflicting transitive
versions), `banDuplicatePomDependencyVersions`, `requireUpperBoundDeps`.

## Plugin 2: jacoco — test coverage

jacoco wires three executions:
| Execution | Phase | Job |
|---|---|---|
| `prepare-agent` | (initialize) | attach a java-agent that records executed lines during tests |
| `report` | `test` | write an HTML/CSV/XML coverage report |
| `check` | `verify` | **fail** the build if coverage is below the minimum |

Our `check` rule requires **60% line coverage**:
```xml
<limit><counter>LINE</counter><value>COVEREDRATIO</value><minimum>0.60</minimum></limit>
```

---

## Step 1: Build — all gates pass

```bash
cd phase8-quality-gates
mvn clean verify
```
You'll see, in order:
- enforcer pass (no output unless it fails),
- 2 tests run,
- `jacoco:report`,
- `jacoco:check` → **"All coverage checks have been met."**,
- `BUILD SUCCESS`.

## Step 2: Read the coverage report

```bash
open target/site/jacoco/index.html   # macOS; or just open it in a browser
```
`Discount` shows ~100% line coverage (both branches are tested). This HTML report is what
teams publish in CI to track coverage over time.

## Step 3: Break the enforcer gate on purpose

Add the banned dependency to `<dependencies>`:
```xml
<dependency>
    <groupId>commons-collections</groupId>
    <artifactId>commons-collections</artifactId>
    <version>3.2.1</version>
</dependency>
```
Run `mvn validate`. The build **fails immediately**:
```
Found Banned Dependency: commons-collections:commons-collections:jar:3.2.1
```
That's the gate doing its job. Remove the dependency.

## Step 4: Break the coverage gate on purpose

Delete the `noDiscountForFewerThanThree` test (so the `else` path is uncovered) and run
`mvn clean verify`. Now jacoco's `check` fails:
```
Rule violated for bundle ...: lines covered ratio is 0.5x, but expected minimum is 0.60
```
Restore the test.

---

## The Wider Quality-Plugin Family (know they exist)

| Plugin | Catches |
|---|---|
| **checkstyle** | code style / formatting violations |
| **spotbugs** | likely bugs via bytecode analysis |
| **pmd** | code smells, copy-paste |
| **spotless / fmt** | auto-formats code (can fail if unformatted) |
| **versions-maven-plugin** | reports available dependency/plugin upgrades |
| **sonar** (scanner) | aggregates all of the above into a dashboard (boost-system-test uses Sonar) |

You don't need to master each — recognise the category: "a plugin bound to `validate`/
`verify` that fails the build when a rule is broken."

---

## What You Now Know

- **enforcer** fails the build on bad environment / banned or conflicting dependencies (`validate` phase)
- **jacoco** measures coverage (`prepare-agent` → `report` → `check`) and can fail below a threshold
- Quality gates catch problems in CI, early and automatically
- checkstyle / spotbugs / pmd / spotless / sonar are the broader family

---

## One Final Step

You've now built every major plugin category by hand. Time to go back to the real,
91-module project and read it with new eyes.

👉 [Phase 9: Reading the real reactor](../phase9-reading-real-reactor/README.md)


# Interview Q&A — Maven Build & Plugins

Distilled from the hands-on phases. Each answer is short enough to say out loud, with the
phase to revisit if you want the runnable proof. Practice saying these in your own words.

> **Tip:** interviewers rarely want a textbook definition — they want to hear that you've
> actually *used* it and understand the *why*. Lead with the purpose, then the mechanism.

---

## A. Fundamentals

**Q1. What is Maven, in one sentence?**
A build tool that turns source code into a tested, packaged, publishable artifact using a
declarative `pom.xml` and a fixed build lifecycle driven by plugins. *(Phase 0)*

**Q2. Explain the build lifecycle.**
It's an ordered chain of phases — `validate → compile → test → package → verify → install →
deploy`. Running any phase runs it **and every phase before it**. `clean` and `site` are
separate lifecycles. *(Phase 0)*

**Q3. What's the difference between a phase, a goal, and a plugin?**
A **plugin** provides **goals** (individual tasks). Each goal is **bound** to a **phase**.
So a phase is *when*, a goal is *what*, a plugin is *who provides it*. *(Phase 0)*

**Q4. Why does `mvn package` build a jar even if my pom declares no plugins?**
Because the `jar` packaging type has **default bindings**: `compiler:compile` on `compile`,
`surefire:test` on `test`, `jar:jar` on `package`. Maven runs them for you. *(Phase 0)*

**Q5. What are GAV coordinates?**
`groupId:artifactId:version` — the unique address of an artifact in any repository. They
identify dependencies and your own output. *(Phase 0)*

**Q6. `install` vs `deploy`?**
`install` copies the artifact to your **local** `~/.m2` repo (for other local builds);
`deploy` uploads it to a **remote** repository (for the whole team). *(Phase 0)*

---

## B. Dependencies & Versions

**Q7. Explain dependency scopes.**
They control availability and bundling: `compile` (default, everywhere, bundled), `test`
(tests only, not bundled), `provided` (compile-time, supplied at runtime), `runtime` (run
only, bundled). *(Phase 1)*

**Q8. What does `dependencyManagement` do? Is it the same as `dependencies`?**
No. `dependencyManagement` only **declares versions/config**; it doesn't add anything to the
classpath. A child that actually needs the dependency declares it **without a version** and
inherits the managed one. It's how you keep every module on the same version. *(Phase 3)*

**Q9. What is a BOM and how do you use it?**
A "Bill of Materials" is a `pom`-type artifact you `import` into `dependencyManagement`
(`<scope>import</scope>`). It manages a whole family of versions at once — e.g. import the
AWS SDK BOM and then use any AWS artifact version-free. *(Phase 3)*

**Q10. How do you avoid editing 90 poms to release a new version?**
CI-Friendly Versions: `<version>${revision}${changelist}</version>` with `revision` as a
property, overridable via `-Drevision=2.5.0`. The **flatten-maven-plugin** then rewrites the
published pom so it contains the resolved literal version, not `${revision}`. *(Phase 7)*

**Q11. Why is flatten-maven-plugin required with `${revision}`?**
A pom installed to a repo must not contain an unresolved `${revision}` — downstream
consumers couldn't resolve it. flatten writes a `.flattened-pom.xml` with the real version
and installs that. *(Phase 7)*

---

## C. Testing (the big one)

**Q12. surefire vs failsafe — what's the difference and why two plugins?**
**surefire** runs **unit** tests in the `test` phase; **failsafe** runs **integration**
tests in `integration-test`/`verify`. Two plugins so slow/flaky integration tests don't
block a quick `mvn package`, yet still fail the build under `mvn verify`. *(Phase 5)*

**Q13. How does Maven decide which plugin runs a given test class?**
By **naming convention**: `*Test`/`Test*`/`*Tests` → surefire; `*IT`/`IT*`/`*ITCase` →
failsafe. *(Phase 1, 5)*

**Q14. Why does failsafe split into two goals (`integration-test` and `verify`)?**
So failures are **deferred** to the `verify` goal. That leaves a window
(`post-integration-test`) for teardown (stop containers, clean DB) to run **before** the
build is failed. *(Phase 5)*

**Q15. `mvn test` vs `mvn verify` — which runs integration tests?**
`mvn test` runs only unit tests (fast). `mvn verify` reaches `integration-test` and runs the
failsafe ITs plus quality gates — this is what CI runs. *(Phase 5)*

**Q16. `-DskipTests` vs `-Dmaven.test.skip=true`?**
`-DskipTests` compiles tests but doesn't run them. `-Dmaven.test.skip=true` doesn't even
compile them. *(Phase 1)*

**Q17. How would you enforce a minimum test coverage?**
The **jacoco** plugin: `prepare-agent` records executed lines during tests, `report`
generates the HTML, and `check` fails the build below a configured ratio (e.g. 60% lines).
*(Phase 8)*

---

## D. Packaging & Multi-Module

**Q18. Why can't you run a normal jar with `java -jar`, and how do you fix it?**
A plain jar has no dependencies and no `Main-Class` manifest entry. Build an **uber-jar**
with the **shade** plugin (or spring-boot/assembly), which bundles dependencies and writes
the manifest via a transformer. *(Phase 2)*

**Q19. shade vs assembly vs spring-boot plugin?**
All make a runnable bundle. **shade** merges everything into one flat jar (relocations
possible); **assembly** builds custom archives (zip/tar with scripts); **spring-boot
repackage** makes a Boot executable jar with a nested-jar layout. *(Phase 2)*

**Q20. What is the reactor?**
Maven's mechanism for building multiple modules together, automatically ordered by their
inter-dependencies. `pizza-model` builds before `pizza-app` because app depends on it.
*(Phase 3)*

**Q21. How do you build just one module and its dependencies?**
`mvn -pl <module> -am install` — `-pl` picks the module, `-am` ("also make") builds its
upstream prerequisites. *(Phase 3)*

**Q22. How do you share *test* code (fixtures) across modules?**
Publish the producing module's test classes as a **test-jar** (`maven-jar-plugin`
`test-jar` goal), then depend on it with `type=test-jar`, `classifier=tests`, `scope=test`.
*(Phase 4)*

**Q23. What is resource filtering and when is it dangerous?**
It replaces `${...}` placeholders in resources at build time (great for stamping the
version). **Never filter binaries** (images/fonts) — it corrupts them; keep them in a
separate non-filtered resource block. *(Phase 4)*

---

## E. Code Generation & Quality

**Q24. How does generated code get compiled?**
A generator (e.g. **openapi-generator**) writes `.java` into `target/generated-sources`
during the `generate-sources` phase. Since that's not `src/main/java`, **build-helper**'s
`add-source` goal registers it as a source root so `compile` picks it up. *(Phase 6)*

**Q25. Why is generated code under `target/` and git-ignored?**
It's **reproducible and disposable** — regenerated on every build from the spec, so it's
never edited by hand or committed. *(Phase 6)*

**Q26. What's a "quality gate" and give two examples.**
An automated rule that fails the build when violated. **enforcer** (ban a dependency,
require Java 21+, detect version conflicts) and **jacoco check** (minimum coverage). Others:
checkstyle, spotbugs, pmd, sonar. *(Phase 8)*

**Q27. How would you stop someone adding a banned library?**
enforcer's `bannedDependencies` rule with the GA in `<excludes>`, bound to the `validate`
phase so it fails before compiling. *(Phase 8)*

---

## F. "Walk me through this build" (the boost-system-test story)

**Q28. Describe a real enterprise Maven build you've read.**
A 91-module reactor with three POM layers (company parent → project root → modules). It uses
CI-friendly versions (`${revision}${changelist}`) with flatten; imports BOMs for AWS SDK and
OpenTelemetry; **skips surefire** and runs everything in **failsafe** (Cucumber integration
tests, parallel + sequential, with an AspectJ java-agent); each `*-gen` module runs
**openapi-generator** to build API clients; and the runner module uses **shade** to produce
one executable jar plus **truezip** to externalise resources for Docker. *(Phase 9)*

**Q29. Why would a project skip surefire entirely?**
Its whole suite is integration-style (it calls real deployed services), so there are no unit
tests to run — all testing happens in failsafe at `verify`. *(Phase 5, 9)*

**Q30. How are the generated API clients shared with the test modules?**
Each `*-gen` module produces a jar of generated models/clients; the `*-cucumber-*` test
modules declare it as a normal dependency and call the typed client in step definitions.
*(Phase 6, 9)*

---

## G. Quick-Fire (one-liners)

- **What's `~/.m2`?** Your local repository cache. *(Phase 0)*
- **What does `mvn dependency:tree` show?** The full transitive dependency graph. *(Glossary)*
- **What does `mvn help:effective-pom` show?** The fully-resolved pom after inheritance and management. *(Glossary)*
- **What's a SNAPSHOT?** A mutable, in-development version that can be re-published. *(Phase 0)*
- **Where do plugin versions get centralised?** `<pluginManagement>`. *(Phase 3)*
- **Which phase runs first?** `validate`. *(Phase 0)*
- **What's the difference between a parent and an aggregator?** Parent = inheritance; aggregator = lists `<modules>`. Often the same pom does both. *(Phase 3)*

---

## How to Practice

1. Pick a question, answer it **out loud** without looking.
2. If you stumble, open the referenced phase and **run the build** to see it.
3. For Q12 / Q18 / Q24 (the most-asked), be ready to **draw the lifecycle** and point to
   where each plugin binds.


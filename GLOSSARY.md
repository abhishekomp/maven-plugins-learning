# Glossary — Maven Terms & Plugins

Quick definitions for every term and plugin used in this learning path. Skim it before
interviews; the phase number tells you where to see it in action.

---

## Core Maven Concepts

| Term | Meaning |
|---|---|
| **POM** | "Project Object Model" — the `pom.xml` file that defines a project: its identity, dependencies, and build. *(Phase 0)* |
| **GAV** | **G**roupId : **A**rtifactId : **V**ersion — the unique coordinates that identify any artifact in a repository. *(Phase 0)* |
| **groupId** | Who owns the artifact, reverse-domain style (e.g. `com.example`). *(Phase 0)* |
| **artifactId** | The project's own name (e.g. `pizza-app`). *(Phase 0)* |
| **version** | Which release. `-SNAPSHOT` suffix = an in-development, mutable version. *(Phase 0)* |
| **packaging** | The artifact type a project produces: `jar` (default), `pom` (aggregator/parent), `war`, etc. *(Phase 0, 3)* |
| **Lifecycle** | A fixed, ordered list of phases. The three built-in lifecycles are `clean`, `default`, and `site`. *(Phase 0)* |
| **Phase** | A named step in a lifecycle (e.g. `compile`, `test`, `package`, `verify`, `install`). Running a phase runs it and **all earlier phases**. *(Phase 0)* |
| **Goal** | A single task provided by a plugin (e.g. `jar:jar`, `surefire:test`). *(Phase 0)* |
| **Binding** | The link that makes a goal run during a phase. Your `packaging` type sets default bindings; plugins add/override them. *(Phase 0)* |
| **Default bindings** | The goals Maven runs automatically for a packaging type — why `mvn package` builds a jar with no plugin config. *(Phase 0)* |
| **Reactor** | Maven's engine that builds multiple modules in the correct dependency order from one command. *(Phase 3)* |
| **Module** | A sub-project inside a multi-module build, listed in the parent's `<modules>`. *(Phase 3)* |
| **Parent POM** | A `packaging=pom` project whose `<properties>`, `<dependencyManagement>`, and plugin config are **inherited** by children. *(Phase 3)* |
| **Inheritance** | A child POM automatically receiving the parent's configuration. *(Phase 3)* |
| **Aggregation** | A parent listing `<modules>` so one build covers them all (often the same POM as the parent). *(Phase 3)* |
| **Local repository** | `~/.m2/repository` — where `install` puts artifacts so other local builds can use them. *(Phase 0)* |
| **Remote repository** | A shared server (e.g. Nexus, Artifactory, Maven Central) that `deploy` uploads to. *(Phase 0)* |
| **Transitive dependency** | A dependency pulled in indirectly because one of your direct dependencies needs it. *(Phase 3)* |

---

## Dependencies & Versions

| Term | Meaning |
|---|---|
| **Scope** | When a dependency is available and whether it's bundled: `compile` (default), `test`, `provided`, `runtime`, `system`, `import`. *(Phase 1)* |
| `compile` scope | Available everywhere and bundled into the artifact. The default. *(Phase 1)* |
| `test` scope | Available only when compiling/running tests; **not** bundled (e.g. JUnit). *(Phase 1)* |
| `provided` scope | Needed to compile, but supplied at runtime by the container (e.g. Servlet API). *(Phase 1)* |
| `runtime` scope | Not needed to compile, but needed to run and bundled (e.g. a JDBC driver). *(Phase 1)* |
| **dependencyManagement** | A section that **declares versions/config without adding dependencies**. Children reference the dependency without a `<version>` and inherit it. Prevents version drift. *(Phase 3)* |
| **BOM** | "Bill of Materials" — a `pom`-type artifact imported (`<scope>import</scope>`) to manage a whole family of versions at once (e.g. AWS SDK BOM). *(Phase 3)* |
| **pluginManagement** | Like `dependencyManagement` but for plugin versions/config. *(Phase 3)* |
| **CI-Friendly Versions** | Using `<version>${revision}${changelist}</version>` so one property (or `-Drevision=`) versions every module. *(Phase 7)* |
| `${revision}` / `${changelist}` / `${sha1}` | The three special properties Maven allows inside `<version>` for CI-friendly versioning. *(Phase 7)* |
| **Version range** | A constraint like `[21,)` ("21 or higher") used by enforcer rules. *(Phase 8)* |

---

## Testing

| Term | Meaning |
|---|---|
| **Unit test** | A fast, isolated test (no network/DB). Run by **surefire** in the `test` phase; named `*Test`. *(Phase 1, 5)* |
| **Integration test** | A slow test that exercises real I/O (server, DB, container). Run by **failsafe** in `integration-test`/`verify`; named `*IT`. *(Phase 5)* |
| **Naming convention** | The suffix that routes a test to a plugin: `*Test` → surefire, `*IT` → failsafe. *(Phase 1, 5)* |
| **Deferred failure** | failsafe records IT failures but only fails the build at the `verify` goal, so teardown can run first. *(Phase 5)* |
| **Test coverage** | The percentage of code executed by tests, measured by **jacoco**. *(Phase 8)* |
| **Quality gate** | An automated rule that fails the build when violated (banned dependency, low coverage, etc.). *(Phase 8)* |

---

## Build Outputs & Resources

| Term | Meaning |
|---|---|
| **`target/`** | The build output directory (compiled classes, jars, generated sources, reports). Never committed. *(Phase 0)* |
| **Uber-jar / fat jar** | A single jar bundling your classes **plus** all dependencies, runnable with `java -jar`. Built by **shade**. *(Phase 2)* |
| **Manifest** | `META-INF/MANIFEST.MF` inside a jar; its `Main-Class` entry makes `java -jar` work. *(Phase 2)* |
| **Transformer** | A shade plugin component that post-processes the merged jar (e.g. writes the `Main-Class`). *(Phase 2)* |
| **Resource filtering** | Replacing `${...}` placeholders inside resource files at build time using POM properties. *(Phase 4)* |
| **test-jar** | A second artifact (classifier `tests`) containing a module's **test** classes, so other modules can reuse fixtures. *(Phase 4)* |
| **Classifier** | An extra label distinguishing artifacts with the same GAV (e.g. `tests`, `sources`, `javadoc`). *(Phase 4)* |
| **Source root** | A folder the compiler treats as source. `src/main/java` is the default; **build-helper** adds more. *(Phase 6)* |
| **generate-sources phase** | The lifecycle phase (before `compile`) where code generators write `.java` files. *(Phase 6)* |
| **Flattened POM** | The cleaned `.flattened-pom.xml` (with `${revision}` resolved) that flatten installs instead of the templated source POM. *(Phase 7)* |

---

## The Plugins (and their key goals)

| Plugin | Key goal(s) | What it does | Phase |
|---|---|---|---|
| **maven-compiler-plugin** | `compile`, `testCompile` | Compiles Java sources at a target language level | 0, 1 |
| **maven-surefire-plugin** | `test` | Runs **unit** tests in the `test` phase | 0, 1, 5 |
| **maven-failsafe-plugin** | `integration-test`, `verify` | Runs **integration** tests, defers failure to `verify` | 5 |
| **maven-jar-plugin** | `jar`, `test-jar` | Builds the main jar; optionally a test-jar | 0, 4 |
| **maven-resources-plugin** | `resources`, `copy-resources` | Copies/filters resources into `target` | 4 |
| **maven-shade-plugin** | `shade` | Builds a runnable uber-jar; writes the `Main-Class` | 2 |
| **maven-assembly-plugin** | `single` | Builds custom bundles (zip/tar.gz, jar-with-dependencies) | 2 (mention) |
| **spring-boot-maven-plugin** | `repackage` | Builds an executable Spring Boot jar | 2 (mention) |
| **openapi-generator-maven-plugin** | `generate` | Generates Java models/clients from an OpenAPI spec | 6 |
| **build-helper-maven-plugin** | `add-source` | Registers a generated folder as a compile source root | 6 |
| **flatten-maven-plugin** | `flatten`, `clean` | Resolves `${revision}` and installs a clean POM | 7 |
| **maven-enforcer-plugin** | `enforce` | Fails the build on rule violations (Java version, banned deps) | 8 |
| **jacoco-maven-plugin** | `prepare-agent`, `report`, `check` | Measures coverage; can fail below a threshold | 8 |
| **maven-cucumber-reporting** | `generate` | Builds an HTML Cucumber report (used in boost-system-test) | 9 (mention) |
| **truezip-maven-plugin** | `move` | Moves resources out of a jar (used in boost-system-test) | 9 (mention) |
| **go-offline-maven-plugin** | `resolve-dependencies` | Pre-fetches dependencies for offline/CI builds | 9 (mention) |
| **versions-maven-plugin** | `display-dependency-updates` | Reports available dependency/plugin upgrades | 8 (mention) |
| **checkstyle / spotbugs / pmd / spotless** | various | Style / bug / smell / formatting quality gates | 8 (mention) |

---

## Handy Commands Cheat-Sheet

| Command | Does |
|---|---|
| `mvn compile` | Compile main sources |
| `mvn test` | Compile + run unit tests (surefire) |
| `mvn package` | Build the jar |
| `mvn verify` | Run integration tests + quality gates |
| `mvn install` | Put the artifact in `~/.m2` for local reuse |
| `mvn deploy` | Upload to a remote repository |
| `mvn clean` | Delete `target/` |
| `mvn -pl <module> -am install` | Build one module **and** its prerequisites |
| `mvn dependency:tree` | Show the full (transitive) dependency graph |
| `mvn help:effective-pom` | Show the fully-resolved POM after inheritance |
| `mvn -DskipTests package` | Build but don't **run** tests (still compiles them) |
| `mvn -Dmaven.test.skip=true package` | Don't even **compile** tests |
| `mvn install -Drevision=2.5.0` | Override the CI-friendly version |


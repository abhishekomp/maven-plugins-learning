# Phase 4: Resource Filtering + Sharing Test Code (`test-jar`)

## Goal

Two independent, very common techniques in one phase:

- **A) Resource filtering** — replace `${...}` placeholders inside resource files at build
  time (e.g. stamp the version into a `.properties` file).
- **B) `test-jar`** — publish a module's **test** classes as a reusable artifact so other
  modules can share test fixtures/helpers.

Both appear throughout `boost-system-test` (the `jar_runner_include` profile filters
resources; the `commons` modules share helpers as test-jars).

---

## The Layout

```
phase4-resources-and-testjar/
├── pom.xml                       ← parent
├── pizza-testsupport/            ← publishes a test-jar of shared fixtures
│   └── src/test/java/.../PizzaFixtures.java
└── pizza-consumer/               ← filters resources + reuses the test-jar
    ├── src/main/resources/app.properties   (has ${...} placeholders)
    └── src/test/java/.../ConsumerTest.java
```

---

## Concept A: Resource Filtering

Open `pizza-consumer/src/main/resources/app.properties`:
```properties
app.name=${app.name}
app.version=${project.version}
```
And the consumer `pom.xml` turns filtering **on**:
```xml
<resources>
    <resource>
        <directory>src/main/resources</directory>
        <filtering>true</filtering>
    </resource>
</resources>
```
At build time Maven replaces `${app.name}` (a parent property) and `${project.version}`
(a built-in) with their real values, and writes the result to `target/classes`.

> ⚠️ Filtering binaries (images, fonts) corrupts them — only filter text resources, and
> keep binary resources in a separate, non-filtered `<resource>` block.

## Concept B: The `test-jar`

By default a module publishes only its **main** classes. `pizza-testsupport` adds the
`test-jar` goal of `maven-jar-plugin`, publishing a **second** artifact (classifier
`tests`) containing its test classes. The consumer depends on it:
```xml
<dependency>
    <groupId>com.example</groupId>
    <artifactId>pizza-testsupport</artifactId>
    <version>${project.version}</version>
    <type>test-jar</type>
    <classifier>tests</classifier>
    <scope>test</scope>
</dependency>
```
Now `ConsumerTest` can use `PizzaFixtures` — code that physically lives in another module.

---

## Step 1: Build (must be `install`, see note)

```bash
cd phase4-resources-and-testjar
mvn clean install
```
`install` is needed because `pizza-consumer` consumes `pizza-testsupport`'s **test-jar
artifact**, which must be placed in your local repo first. You should see
`Tests run: 2, Failures: 0` for the consumer and `BUILD SUCCESS`.

## Step 2: Inspect the filtered output

```bash
cat pizza-consumer/target/classes/app.properties
```
The placeholders are gone — replaced with real values:
```properties
app.name=Tony's Pizzeria
app.version=1.0.0
```
The `${...}` source file became a concrete file during the build. That is filtering.

## Step 3: Confirm the test-jar exists

```bash
ls pizza-testsupport/target/*tests.jar
```
→ `pizza-testsupport-1.0.0-tests.jar`. That is the second artifact — the shared test code.

## Step 4: Break it on purpose

In `pizza-consumer/pom.xml`, temporarily set `<filtering>false</filtering>` and run
`mvn -pl pizza-consumer clean test` from the parent. The `resourcePlaceholdersWereFiltered`
test now **fails**, because `app.version` is the literal string `${project.version}`.
Restore `true`.

---

## What You Now Know

- **Resource filtering** substitutes `${...}` in resources at build time (great for stamping versions)
- Only filter **text**, never binaries
- **`test-jar`** publishes a module's test classes so other modules can reuse fixtures
- Consuming a test-jar needs `type=test-jar`, `classifier=tests`, `scope=test`
- Sharing test code across modules requires `install` (the artifact must be in the repo)

---

## One Question to Think About

> Our tests so far are fast unit tests that run in the `test` phase. But integration tests
> (start a server, hit a DB) are slow and shouldn't block a quick `mvn package`. How do
> teams run them in a **separate** phase so a failure still fails the build, but only when
> you ask for it?

That is **Phase 5: surefire vs failsafe** — the exact split `boost-system-test` uses.

👉 [Move to Phase 5](../phase5-integration-tests/README.md)


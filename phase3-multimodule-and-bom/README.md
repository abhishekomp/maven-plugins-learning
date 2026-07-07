# Phase 3: Multi-Module Reactor + Parent POM + dependencyManagement / BOM

## Goal

By the end of this phase you will be able to:
- Build several modules together with one command (the **reactor**)
- Use a **parent POM** so modules share config, properties, and versions
- Use **`dependencyManagement`** so child modules declare dependencies **without versions**
- Import a **BOM** (Bill of Materials) to manage a whole library family at once
- Depend on one of your **own modules** from another

This is the structural backbone of `boost-system-test` (91 modules, 3 POM layers).

---

## The Layout

```
phase3-multimodule-and-bom/
├── pom.xml                ← PARENT (packaging=pom): lists modules + manages versions
├── pizza-model/           ← a library module (a shared Pizza record)
│   ├── pom.xml
│   └── src/main/java/.../Pizza.java
└── pizza-app/             ← depends on pizza-model + commons-lang3
    ├── pom.xml
    ├── src/main/java/.../Menu.java
    └── src/test/java/.../MenuTest.java
```

---

## Concept 1: The Parent POM and inheritance

Open the parent `pom.xml`. It has `packaging=pom` (it builds no code) and lists:
```xml
<modules>
    <module>pizza-model</module>
    <module>pizza-app</module>
</modules>
```
Each child links back with a `<parent>` block and **inherits** the parent's `<properties>`,
`<dependencyManagement>`, plugin config, and even `groupId`/`version`. Notice the children
do **not** repeat `groupId` or `version` — one version for the whole project.

## Concept 2: dependencyManagement (declare versions once)

The parent's `<dependencyManagement>` only **declares versions**; it adds nothing by itself.
Open `pizza-app/pom.xml` and see:
```xml
<dependency>
    <groupId>org.apache.commons</groupId>
    <artifactId>commons-lang3</artifactId>
    <!-- no <version>! it is inherited from the parent -->
</dependency>
```
Every module that uses commons-lang3 automatically gets the **same** version. To upgrade,
you change it in **one** place (the parent property). This is how big projects avoid
"version drift".

## Concept 3: BOM import (manage a whole family)

The parent imports Jackson's BOM:
```xml
<dependency>
    <groupId>com.fasterxml.jackson</groupId>
    <artifactId>jackson-bom</artifactId>
    <version>${jackson.version}</version>
    <type>pom</type>
    <scope>import</scope>
</dependency>
```
After that, `pizza-model` uses `jackson-databind` with **no version** — the BOM supplies a
consistent set of versions for *all* Jackson modules at once. (boost-system-test imports
the AWS SDK BOM and OpenTelemetry BOM exactly like this.)

## Concept 4: Inter-module dependency drives build order

`pizza-app` depends on `pizza-model`. That is why the reactor always builds `pizza-model`
first — Maven topologically sorts the modules by their dependencies.

---

## Step 1: Build the whole reactor

From the **parent** folder:
```bash
cd phase3-multimodule-and-bom
mvn clean install
```
Watch the **Reactor Build Order** near the top:
```
[INFO] Reactor Build Order:
[INFO] phase3-parent
[INFO] pizza-model
[INFO] pizza-app
```
and at the end a **Reactor Summary** with `SUCCESS` for each. `MenuTest` passes, proving
`pizza-app` successfully used the `Pizza` class from `pizza-model`.

## Step 2: Build just one module (and its prerequisites)

```bash
mvn -pl pizza-app -am install
```
- `-pl pizza-app` = "project list: only pizza-app"
- `-am` = "also make" its required upstream modules (pizza-model)

This `-pl/-am` combo is exactly what the CLAUDE.md commands use
(`mvn verify -pl systemtest-cucumber-userpod ...`).

## Step 3: See managed versions in action

```bash
mvn -pl pizza-app dependency:tree
```
Look at the `commons-lang3` and `jackson-databind` lines — they show the versions that
came from the parent's management, even though the child poms never stated a version.

## Step 4: Break it on purpose

In the **parent** pom, comment out the `commons-lang3` entry in `<dependencyManagement>`,
then run `mvn -pl pizza-app validate`. It fails with **"'dependencies.dependency.version'
is missing"** — because now nothing supplies the version. Restore it. This shows what
`dependencyManagement` is really doing.

---

## What You Now Know

- A **parent POM** (`packaging=pom`) aggregates modules and shares config via inheritance
- The **reactor** builds modules in dependency order from one command
- **`dependencyManagement`** centralises versions; children omit `<version>`
- A **BOM import** manages a whole library family's versions together
- `-pl` / `-am` build a subset of modules

---

## One Question to Think About

> Two test modules need the same helper/fixture code. Copy-pasting is bad. How do you
> share **test** code (not just main code) across modules? And how do you inject values
> like a build timestamp into resource files at build time?

That is **Phase 4: resources filtering + the `test-jar` trick**.

👉 [Move to Phase 4](../phase4-resources-and-testjar/README.md)


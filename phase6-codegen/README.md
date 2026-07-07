# Phase 6: Code Generation (openapi-generator) + build-helper

## Goal

By the end of this phase you will be able to:
- Make a plugin **generate `.java` files** during the build (`generate-sources` phase)
- Understand why generated code lives in `target/`, not `src/`
- Use **build-helper-maven-plugin** to register a generated folder as a **source root**
- Connect this to the `systemtest-api-*-gen` modules you already studied

> If you did the separate "OpenAPI client" learning path, this is the same idea, but here
> the focus is the **build mechanics**: who generates, where it lands, and how it gets compiled.

---

## The Two-Plugin Pair

Code-gen modules almost always combine two plugins:

| Plugin | Goal | Phase | Job |
|---|---|---|---|
| **openapi-generator-maven-plugin** | `generate` | `generate-sources` | read the spec → write `.java` into `target/generated-sources/...` |
| **build-helper-maven-plugin** | `add-source` | `generate-sources` | tell Maven "also compile that folder" |

**Why is build-helper needed?** Maven only compiles `src/main/java` by convention.
Generated code is somewhere else (`target/generated-sources/...`), so without help it would
be ignored. `add-source` adds the folder to the list of source roots the compiler reads.

> Some generators auto-register their output (the openapi plugin can). We deliberately set
> `addCompileSourceRoot=false` here so you can *see* build-helper doing the job — because
> many generators (Avro, protobuf, custom ones) do **not** auto-register, and you must.

---

## The `generate-sources` Phase

This phase runs *before* `compile`, which is exactly why generation goes there:

```
generate-sources ─┬─ openapi-generator:generate   (writes Pizza.java)
                  └─ build-helper:add-source       (registers the folder)
compile ─────────── maven-compiler-plugin:compile  (now compiles Pizza.java too)
test ────────────── surefire runs GeneratedModelTest
```
Within one phase, executions run in the **order they are declared in the pom** — that's why
openapi-generator is declared first, build-helper second.

---

## Step 1: Build

```bash
cd phase6-codegen
mvn clean test
```
Expected: `Tests run: 1, Failures: 0`, `BUILD SUCCESS`. The test compiled against a class
that **did not exist** before the build — proof the whole chain worked.

## Step 2: See the generated file

```bash
find target/generated-sources -name "Pizza.java"
cat target/generated-sources/openapi/src/main/java/com/example/pizza/model/Pizza.java
```
You never wrote this file. It came from `src/main/resources/pizza-api.yaml`. Note it lives
under `target/` — generated code is **disposable** and should be **git-ignored**, never
edited by hand.

## Step 3: Prove build-helper is essential

In `pom.xml`, comment out the **entire build-helper plugin** block, then run `mvn clean test`.
It now **fails to compile**:
```
package com.example.pizza.model does not exist
```
The file is still generated — but Maven never compiled it, because nothing registered the
folder as a source root. Restore the plugin and it works again.

**That is the whole point of build-helper:** turn a generated folder into compiled code.

## Step 4: Map it back to the real project

```xml
<!-- systemtest-api-study-gen / studypod-gen do exactly this two-step dance -->
openapi-generator-maven-plugin : reads study-api spec → target/generated-sources/dmdp-api
build-helper (or auto-register) : makes those generated clients compilable
```
Every `systemtest-cucumber-*` module then depends on the resulting jar. You now understand
the build side of that pattern, not just the code side.

---

## What You Now Know

- Code generators run in the **`generate-sources`** phase (before `compile`)
- Generated code lives under **`target/`** and is disposable / git-ignored
- **build-helper-maven-plugin `add-source`** registers a non-standard folder as a source root
- Same-phase executions run in **pom declaration order**
- This is the build machinery behind every `*-gen` module

---

## One Question to Think About

> The whole project uses `<version>${revision}${changelist}</version>` so all modules share
> one version set from outside the build. How does that actually work, and what plugin
> rewrites the poms so the published artifacts don't contain unresolved `${revision}`?

That is **Phase 7: CI-friendly versions + flatten-maven-plugin**.

👉 [Move to Phase 7](../phase7-ci-versions-flatten/README.md)


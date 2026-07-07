# Phase 0: The Maven Lifecycle & POM Anatomy

## Goal

This is the foundation everything else stands on. By the end you will understand:
- What a **POM** is and the meaning of every tag in it
- What the **build lifecycle** is (the ordered list of *phases*)
- What a **plugin goal** is and how it **binds** to a phase
- Why `mvn package` magically compiles, tests, and jars — without you configuring anything

> Master this and every plugin in later phases becomes trivial: a plugin is just
> *"run goal X during phase Y"*.

---

## The One Big Idea: Lifecycle → Phases → Goals

Maven's `default` build lifecycle is a fixed, ordered list of **phases**. When you run a
phase, Maven runs **that phase and every phase before it**, in order:

```
validate → compile → test → package → verify → install → deploy
```

| Phase | What happens by default |
|---|---|
| `validate` | Check the project is correct |
| `compile` | Compile `src/main/java` → `target/classes` |
| `test` | Compile & run `src/test/java` unit tests |
| `package` | Bundle `target/classes` into `target/*.jar` |
| `verify` | Run integration tests / checks |
| `install` | Copy the jar into your **local repo** (`~/.m2/repository`) so other projects can use it |
| `deploy` | Upload the jar to a **remote** repository |

**A plugin does nothing on its own.** It contributes *goals*, and each goal is **bound**
to a phase. For example the `maven-jar-plugin`'s `jar` goal is bound to `package`. That is
why `mvn package` produces a jar even though *your* pom never mentions the jar plugin —
Maven has **default bindings** for `jar` packaging.

```
mvn package
   │
   ├─ (validate)
   ├─ compile  ── maven-compiler-plugin:compile     ← default binding
   ├─ test     ── maven-surefire-plugin:test         ← default binding
   └─ package  ── maven-jar-plugin:jar               ← default binding
```

---

## The Standard Project Layout (convention over configuration)

Maven assumes this layout so you don't have to configure paths:

```
phase0-lifecycle-and-pom/
├── pom.xml                                   ← the build definition (read its comments!)
├── src/main/java/  com/example/pizza/PizzaShop.java   ← production code
└── (target/  is created by the build - never commit it)
```

`src/main/java` and `target/` are **conventions**. Follow them and everything "just works".

---

## Step 1: Run individual phases and watch the lifecycle

```bash
cd phase0-lifecycle-and-pom

mvn compile      # only compiles -> look in target/classes
mvn test         # compiles, then runs tests (there are none yet, that's fine)
mvn package      # compiles, tests, then builds target/phase0-lifecycle-and-pom-1.0.0.jar
```

After `mvn package`, look:
```bash
ls target
```
You will see `classes/` and the `.jar`. **You configured none of this** — it came from
default bindings for `jar` packaging.

---

## Step 2: See the bindings Maven is using

This command prints exactly which plugin goal runs in each phase:

```bash
mvn help:describe -Dcmd=package
```

You'll see `compile`, `test`, `package` mapped to `maven-compiler-plugin`,
`maven-surefire-plugin`, `maven-jar-plugin`. **That mapping is the heart of Maven.**

---

## Step 3: `clean` is a *different* lifecycle

`clean` is not part of the `default` lifecycle — it belongs to the `clean` lifecycle and
just deletes `target/`. You usually combine them:

```bash
mvn clean package    # wipe target/, then build fresh
```

---

## Step 4: `install` — make your jar reusable

```bash
mvn install
```
This puts the jar into `~/.m2/repository/com/example/phase0-lifecycle-and-pom/1.0.0/`.
Now *another* Maven project on your machine could declare it as a dependency using the
**GAV coordinates** (`com.example:phase0-lifecycle-and-pom:1.0.0`). This is exactly how
modules find each other (Phase 3) and how the company libraries are shared.

---

## Step 5: Read the pom.xml line by line

Open `pom.xml`. Make sure you can explain, out loud:
- the three **GAV** coordinates and why they matter
- what `<packaging>jar</packaging>` changes
- why versions live in `<properties>`
- why there are **no plugins declared** yet (defaults are doing the work)

---

## Step 6: Break it on purpose

Maven needs the core POM elements. In `pom.xml`, comment out the `<version>` line:
```xml
<!-- <version>1.0.0</version> -->
```
Run `mvn validate`. The build **fails fast**:
```
'version' is missing.
```
This shows the POM is a strict contract — the GAV coordinates are mandatory. Put the
`<version>` back.

Now a gentler experiment: change `<version>` to `2.0.0`, run `mvn package`, and look in
`target/`. The jar is renamed `phase0-lifecycle-and-pom-2.0.0.jar`. The version is part of
the artifact's identity. Set it back to `1.0.0`.

---

## What You Now Know

- A POM identifies a project (GAV), its packaging, properties, dependencies, and build
- The `default` lifecycle is an ordered chain of phases; running one runs all prior ones
- Plugins contribute **goals**; goals **bind** to phases; packaging type sets default bindings
- `clean` is a separate lifecycle; `install` publishes to your local `~/.m2` repo

---

## One Question to Think About

> If `mvn package` already builds a jar with no plugin config, then what is a plugin
> *for*? Answer: to **add** goals (run tests a certain way, generate code, build an
> executable jar) or to **reconfigure** the default ones. That is every remaining phase.

👉 [Move to Phase 1](../phase1-compiler-and-surefire/README.md)


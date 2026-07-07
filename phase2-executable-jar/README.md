# Phase 2: Building an Executable Uber-Jar (shade)

## Goal

By the end of this phase you will be able to:
- Explain why a plain `mvn package` jar **cannot** be run with `java -jar`
- Use **maven-shade-plugin** to build a single runnable "uber-jar" (fat jar)
- Understand **transformers** (and the `Main-Class` manifest entry)
- Know the common alternatives (`spring-boot-maven-plugin`, `maven-assembly-plugin`)

This is the exact technique `systemtest-runner` uses to produce `systemtest-runner.jar`.

---

## The Problem (try it first)

A normal jar contains only *your* `.class` files — no dependencies, and no pointer to a
main class. So this fails:

```bash
cd phase2-executable-jar
mvn clean package
```
The build also produces `target/original-phase2-executable-jar-1.0.0.jar` (the plain jar).
If you tried to run *that* one it would fail, because it doesn't contain commons-lang3 and
has no `Main-Class`.

## The Solution: the shade plugin

Open `pom.xml`. The shade plugin:
1. binds its `shade` goal to the `package` phase,
2. merges your classes + all compile/runtime dependencies into one jar,
3. uses a **ManifestResourceTransformer** to write `Main-Class: com.example.pizza.PizzaApp`.

## Step 1: Build and run the uber-jar

```bash
mvn clean package
java -jar target/phase2-executable-jar-1.0.0.jar pepperoni
```
Expected output:
```
Order received for: Pepperoni pizza!
```

It runs with **no classpath flags** — everything it needs is inside the one jar.
`StringUtils.capitalize` (from commons-lang3) worked, proving the dependency was bundled.

## Step 2: Look inside the jar

```bash
unzip -l target/phase2-executable-jar-1.0.0.jar | grep -E "StringUtils|PizzaApp"
```
You will see **both** `com/example/pizza/PizzaApp.class` **and**
`org/apache/commons/lang3/StringUtils.class` inside the same jar. That is "shading".

Check the manifest:
```bash
unzip -p target/phase2-executable-jar-1.0.0.jar META-INF/MANIFEST.MF | grep Main-Class
```
→ `Main-Class: com.example.pizza.PizzaApp`. That line is what makes `java -jar` work.

## Step 3: Break it on purpose

Comment out the entire `<transformers>` block in `pom.xml`, rebuild, and run `java -jar`
again. Now it fails:
```
no main manifest attribute, in target/...jar
```
Because without the manifest transformer, the jar has no `Main-Class`. Restore the block.

---

## What about Spring Boot / assembly?

You'll see three tools for "make a runnable jar" in industry. Same goal, different style:

| Tool | When it's used |
|---|---|
| **maven-shade-plugin** | Plain Java apps / CLI tools (what we used, and what the runner uses) |
| **spring-boot-maven-plugin** | Spring Boot apps — `repackage` goal builds an executable jar with a nested-jar layout |
| **maven-assembly-plugin** | Custom bundles (zip/tar.gz with scripts, configs, the `jar-with-dependencies` descriptor) |

---

## What You Now Know

- A plain jar has neither dependencies nor a `Main-Class`, so it isn't runnable
- shade builds an **uber-jar** that bundles everything and is runnable with `java -jar`
- **Transformers** post-process the merged jar (the manifest one sets the entry point)
- spring-boot and assembly plugins are the common alternatives

---

## One Question to Think About

> Our project is one module. Real systems are many modules (a model module, an app
> module, shared libraries). How do you wire several modules together so one build
> produces all of them in the right order?

That is **Phase 3: the multi-module reactor + parent POM**.

👉 [Move to Phase 3](../phase3-multimodule-and-bom/README.md)


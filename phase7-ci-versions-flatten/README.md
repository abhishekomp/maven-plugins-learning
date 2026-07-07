# Phase 7: CI-Friendly Versions + flatten-maven-plugin

## Goal

By the end of this phase you will be able to:
- Explain `<version>${revision}${changelist}</version>` and **why** big projects use it
- Re-version an entire multi-module project from **one place** (or the command line)
- Understand what **flatten-maven-plugin** does and why it's mandatory with `${revision}`
- Read this exact construct in `boost-system-test`'s root pom

---

## The Problem It Solves

In a 90-module repo, bumping the release version would mean editing `<version>` in 90 files.
**CI-Friendly Versions** fix this: the version becomes a property, set in one place:

```xml
<version>${revision}${changelist}</version>
...
<properties>
    <revision>1.0.0</revision>
    <changelist></changelist>   <!-- or -SNAPSHOT during development -->
</properties>
```

Now one change (or `-Drevision=2.5.0` on the command line) re-versions **everything**.

## The Catch (and why flatten exists)

A pom installed/published to a repository must **not** literally contain `${revision}` —
a downstream project couldn't resolve it. So **flatten-maven-plugin**:
1. resolves `${revision}` / `${changelist}` to real values,
2. writes a clean `.flattened-pom.xml`,
3. makes Maven **install/deploy that flattened pom** instead of the original.

`flattenMode=resolveCiFriendliesOnly` means "only resolve those CI properties, leave the
rest of the pom as-is" — the recommended mode for this use case.

---

## Step 1: Build with the default version

```bash
cd phase7-ci-versions-flatten
mvn clean install
```
Look at the reactor: everything builds as version **1.0.0** (from `<revision>`).

## Step 2: See the flattened pom

```bash
cat pizza-core/.flattened-pom.xml | grep -E "<version>|<artifactId>" | head
```
The flattened pom shows a **literal** `<version>1.0.0</version>` — no `${revision}`. That is
the pom that got installed to `~/.m2`, safe for others to consume.

Compare with the **original** source pom:
```bash
grep version pizza-core/pom.xml
```
The source still uses `${revision}${changelist}` (via the parent). Source stays templated;
the *published* artifact is concrete. That's the whole trick.

## Step 3: Re-version the entire project from the command line

```bash
mvn clean install -Drevision=2.5.0
```
Every module — including the `pizza-core` dependency inside `pizza-extra` — is now `2.5.0`,
without editing a single file. Verify:
```bash
ls ~/.m2/repository/com/example/pizza-core/
```
You'll see both `1.0.0/` and `2.5.0/`. This is how CI pipelines stamp a build number/tag
as the version at release time.

## Step 4: Break it on purpose

Comment out the **flatten-maven-plugin** in the parent pom, run `mvn clean install`, then:
```bash
cat ~/.m2/repository/com/example/pizza-core/1.0.0/pizza-core-1.0.0.pom | grep version
```
Without flatten, the installed pom can contain the unresolved `${revision}` property —
exactly the problem flatten prevents. Restore the plugin.

---

## Mapping to boost-system-test

The real root pom:
```xml
<version>${revision}${changelist}</version>
<properties>
    <revision>0</revision>
    <changelist>-SNAPSHOT</changelist>
</properties>
```
So locally it builds as `0-SNAPSHOT`, and CI overrides `-Drevision=<real version>` at
release. The flatten plugin (inherited from their company parent pom) does the rewriting.

---

## What You Now Know

- `${revision}${changelist}` = **CI-Friendly Versions**: one property versions all modules
- You can override it per build with `-Drevision=...` (CI stamps the release version)
- A published pom must not contain `${revision}` → **flatten-maven-plugin** rewrites it
- `flattenMode=resolveCiFriendliesOnly` is the standard mode

---

## One Question to Think About

> How do teams stop a bad dependency (a banned version, a duplicate, a wrong Java level)
> from ever entering the build, and how do they measure how much code their tests cover?

That is **Phase 8: quality gates (enforcer + jacoco)**.

👉 [Move to Phase 8](../phase8-quality-gates/README.md)


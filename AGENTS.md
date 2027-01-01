# judo-meta-jcl - Project Documentation

## Project Overview


**Repository:** BlackBeltTechnology/judo-meta-jcl
**License:** Eclipse Public License 2.0 (EPL-2.0)
**Java Version:** 21
**Build System:** Maven 3.9.4 with Tycho 4.0.13 (Eclipse plugin build)

1. Defines the **JCL (JUDO Computed Language)** metamodel — a typed expression and statement DSL for the JUDO platform
2. Extends **JQL (JUDO Query Language)** with imperative constructs: variable declarations, control flow (if/else/for/while), CRUD operations (create/delete/unset), and object navigation
3. Built as an **Xtext grammar** that generates an ANTLR parser, EMF Ecore model, validators, and Eclipse IDE tooling
4. Packaged for three runtimes: **Eclipse plugin**, **standalone Java**, and **OSGi bundle**
5. Distributed via **Maven artifacts** and an **Eclipse P2 update site**

## Code Instructions

1. First think through the problem, read the codebase for relevant files.
2. Before you make any major changes, check in with me and I will verify the plan.
3. Please every step of the way just give me a high level explanation of what changes you made.
4. Make every task and code change you do as simple as possible. We want to avoid making any massive or complex changes. Every change should impact as little code as possible. Everything is about simplicity.
5. Maintain a documentation file that describes how the architecture of the app works inside and out.
6. Never speculate about code you have not opened. If the user references a specific file, you MUST read the file before answering. Make sure to investigate and read relevant files BEFORE answering questions about the codebase. Never make any claims about code before investigating unless you are certain of the correct answer - give grounded and hallucination-free answers.
7. For implementation use TDD (Test-Driven Development): write or update tests first to define the expected behaviour, verify they fail, then write the minimal implementation to make them pass.
8. Use DRY (Don't Repeat Yourself): extract reusable logic into separate classes, utilities, or components. If the same pattern appears in multiple places, refactor it into a shared helper.

## Directory Structure

```
judo-meta-jcl/
├── model/              # Core: Xtext grammar, Ecore metamodel, runtime parser, validator
├── model-test/         # JUnit 5 + Xtend parsing and validation tests
├── osgi/               # OSGi bundle wrapping model for non-Eclipse containers
├── osgi-itest/         # Pax Exam integration tests in Apache Karaf
├── feature/            # Eclipse feature packaging
├── site/               # Eclipse P2 update site
├── ide/                # IDE support (parent)
│   ├── ide-common/     # Shared IDE scope providers
│   ├── ui/             # Eclipse editor: content assist, labels, outline, quickfix
│   └── feature/        # IDE feature packaging
├── .github/            # CI workflows, issue templates
├── .mvn/               # Maven wrapper configuration
└── pom.xml             # Root parent POM
```

## Core Modules

### Grammar and Model Layer

| Module | Type | Purpose |
|--------|------|---------|
| `model/` | eclipse-plugin | Xtext grammar (`JclDsl.xtext`), MWE2 code generation workflow, Ecore metamodel, runtime `JclParser`, `JclDslValidator`, `JclDslScopeProvider`, `JclDslRuntimeModule`, XMI resource factory. Generated code in `src/main/xtext-gen/` and `xtend-gen/`. |

### Packaging Layer

| Module | Type | Purpose |
|--------|------|---------|
| `osgi/` | bundle | Apache Felix maven-bundle-plugin repackages model as OSGi bundle. `JclDslModelBundleTracker` auto-discovers JCL models from bundle headers (`JclDsl-Models`). |
| `feature/` | eclipse-feature | Eclipse feature descriptor for P2 installation of the model plugin. |
| `site/` | eclipse-repository | P2 update site aggregating all features for Eclipse distribution. |

### IDE Layer

| Module | Type | Purpose |
|--------|------|---------|
| `ide/ide-common/` | eclipse-plugin | Common IDE utilities and scope providers shared across IDE modules. |
| `ide/ui/` | eclipse-plugin | Eclipse editor integration: `JclDslProposalProvider` (content assist), `JclDslLabelProvider` (labels), `JclDslOutlineTreeProvider` (outline), `JclDslQuickfixProvider` (quickfix), `JclDslUiModule` (Guice config). |
| `ide/feature/` | eclipse-feature | Eclipse feature packaging IDE plugins for distribution. |

### Testing Layer

| Module | Type | Purpose |
|--------|------|---------|
| `model-test/` | pom | JUnit 5 with Xtext test extensions. `JclDslParsingTest.xtend` covers: comments, declarations, assignments, temporal types, create statements, blocks, control flow, calls, lambdas, returns, immutability, type casting. Uses `JclDslInjectorProvider` for Guice setup. |
| `osgi-itest/` | pom | Pax Exam 4.13.5 tests in Apache Karaf 4.5.1. `JclModelLoadITest` verifies bundle loading and service registration. |

## Technology Stack

### Core Technologies

- **Xtext 2.39.0** — DSL framework for grammar definition, parser generation, and IDE integration
- **Eclipse EMF** — Ecore metamodel and model management (XMI serialization)
- **ANTLR** — Parser generator (case-insensitive parsing enabled)
- **Google Guice** — Dependency injection throughout Xtext runtime
- **Xtend** — JVM language used for validators, scope providers, generators (compiles to `xtend-gen/`)
- **MWE2** — Modeling Workflow Engine for Xtext code generation pipelines
- **judo-meta-jql 1.0.4** — Parent query language that JCL extends

### Build & Quality

- **Maven 3.9.4** with **Tycho 4.0.13** for Eclipse plugin builds
- **Maven Wrapper** (`./mvnw`) included for reproducible builds
- **JUnit 5.9.1** (Jupiter) — unit testing
- **Pax Exam 4.13.5** + **Apache Karaf 4.5.1** — OSGi integration testing
- **JaCoCo 0.8.16** — code coverage
- **SonarQube** (Maven plugin 3.9.1) — static analysis (runs on `develop` branch in CI)
- **Apache Felix maven-bundle-plugin 6.0.0** — OSGi bundle generation
- **Flatten Maven Plugin** — CI/CD-friendly version management

## Build Commands

```bash
# Full build (compile + generate + test + package)
./mvnw clean install

# Build without tests
./mvnw clean install -DskipTests

# Run only unit tests
./mvnw -pl model-test test

# Run OSGi integration tests
./mvnw -pl osgi-itest verify

# Regenerate Xtext artifacts from grammar
./mvnw -pl model generate-sources

# Sign artifacts for release
./mvnw clean install -Psign-artifacts

# Test deployment to /tmp
./mvnw clean deploy -Prelease-dummy
```

### Maven Profiles

| Profile | Purpose |
|---------|---------|
| `modules` | **Active by default.** Includes all submodules in the build. |
| `sign-artifacts` | GPG-signs all artifacts. Requires GPG keyname and passphrase in `settings.xml`. |
| `release-dummy` | Test deployment to `/tmp` directory. |
| `release-judong` | Deploy to BlackBelt Nexus (`blackbelt-nexus-distribution`). |
| `release-central` | Deploy to Maven Central via Sonatype OSSRH. Requires `sign-artifacts`. |
| `generate-github-asciidoc-diagrams` | Generate architecture diagrams for documentation. |
| `update-source-code-license` | Update EPL v2 license headers across source files. |

## Key Configuration Files

| File | Purpose |
|------|---------|
| `pom.xml` | Root parent POM with all dependency versions, profiles, and plugin configuration |
| `model/src/main/java/hu/blackbelt/judo/meta/jcl/JclDsl.xtext` | Xtext grammar defining the JCL language |
| `model/src/main/java/hu/blackbelt/judo/meta/jclinternal/GenerateJclDsl.mwe2` | MWE2 workflow for Xtext code generation |
| `model/src/main/java/hu/blackbelt/judo/meta/jcl/runtime/JclParser.java` | Standalone runtime parser entry point |
| `model/src/main/java/hu/blackbelt/judo/meta/jcl/validation/JclDslValidator.xtend` | Custom validation rules (e.g., `noDanglingNavigation`) |
| `model/src/main/java/hu/blackbelt/judo/meta/jcl/JclDslRuntimeModule.xtend` | Guice bindings (binds `JqlTerminalConverters`) |
| `osgi/src/main/java/hu/blackbelt/judo/meta/jcl/osgi/JclDslModelBundleTracker.java` | OSGi bundle tracker for auto-loading JCL models |
| `.maven.xml` | Maven settings template with Nexus repository configuration |
| `.mvn/extensions.xml` | Maven wagon extensions for WebDAV support |
| `.mvn/jvm.config` | JVM configuration for Maven builds |
| `.github/workflows/build.yml` | Main CI/CD pipeline (build, deploy, release) |

## Development Environment

**Required:**
- Java 21 JDK
- Maven 3.5.4+ (or use `./mvnw`)
- BlackBelt Nexus credentials (see `.maven.xml` template for `settings.xml` configuration)

**For Eclipse development:**
- Eclipse with m2e, Modeling Tools (EMF, Xtext, Xtend, MWE2)
- Or the prebuilt JUDO Eclipse distribution

## Git Workflow

- **Main Branch:** `develop`
- **Release Branch:** `master` (contains latest released sources)
- **Versioning:** `1.0.2-SNAPSHOT` (current), using CI-computed versions like `1.0.2.develop_N`
- **Branching Model:** GitFlow — `feature/JNG-*`, `release/*`, `bugfix/JNG-*`, `hotfix/JNG-*`, `support/JNG-*`
- **Commit Convention:** Every commit must reference a JIRA ticket (`JNG-xxx`)
- **Version Duality:** Maven `-SNAPSHOT` ↔ Eclipse `.qualifier` — Tycho aligns both during build

## Important Notes

1. **JCL extends JQL** — the grammar inherits from `hu.blackbelt.judo.meta.jql.JqlDsl`. Changes to the upstream JQL grammar can affect JCL parsing.
2. **Generated code must not be hand-edited** — files in `src/main/xtext-gen/` and `xtend-gen/` are regenerated from the grammar. Custom logic goes in `src/main/java/`.
3. **Xtend files** (`.xtend`) compile to Java in `xtend-gen/` directories. The Xtend compiler runs as a Maven plugin during build.
4. **ANTLR parser is case-insensitive** — the grammar configures `ignoreCase = true` in the MWE2 workflow.
5. **OSGi bundle discovery** uses the `JclDsl-Models` manifest header — bundles containing JCL models must declare this header for automatic loading by `JclDslModelBundleTracker`.
6. **Tycho dual versioning** — Maven uses `-SNAPSHOT` while Eclipse uses `.qualifier`. The Tycho versions plugin reconciles both in every build.
7. **Non-public dependencies** — the project requires BlackBelt Nexus repository access. Set credentials in Maven `settings.xml` per the `.maven.xml` template.

## Related Documentation

- [README.md](README.md) — Project overview, compilation, installation, and troubleshooting
- [.github/CIFLOW.md](.github/CIFLOW.md) — CI/CD workflow diagrams, branching strategy, and version policy

<!-- dox-doctrine -->
## Documentation Update Protocol (WRITE discipline)

Per-directory `AGENTS.md` files form a tree. Each directory `AGENTS.md` is the
per-file record for the files in that directory. This module-root `AGENTS.md`
holds doctrine + architecture pointers only — never a per-file index.

**Keep the root lean.** This file loads into every agent turn — every byte costs
tokens on every turn. A verbose root file buries the rules the model must follow
(signal dilution) and measurably degrades adherence; a lean file keeps doctrine
salient. Default assumption: your update does NOT belong in the root — route it
by the table below.

**Route every doc update by kind:**

| Kind of update | Goes in |
|---|---|
| New file in a directory, or its per-file detail / change history | Nearest directory `AGENTS.md`. Add a `` | `<basename>` | <purpose> | `` row, path-alphabetical. |
| Data flow, protocol, architecture rationale | `docs/architecture.md` or a `docs/<topic>.md` |
| End-user / developer setup | `README.md` |
| Cross-cutting rule every agent needs every turn (rare) | this module-root `AGENTS.md` |

**Read before editing (chain walk).** Before editing a file, read the nearest
`AGENTS.md` chain root→leaf so you know the file's recorded purpose, contracts,
and change history. Do not edit blind.

**Update after editing (closeout pass).** After changing a file, update its row
in the nearest directory `AGENTS.md`: find the file's row, update its purpose in
place; if absent, add it in path-alphabetical order. New directory → scaffold
its `AGENTS.md`. One row per file. The purpose carries a one-line summary, key
exported symbols, contracts/invariants, and `See change: <id>` history.

**Row style (caveman).** Short declarative fragments. Drop articles. Subject →
verb → object, present tense. One fact per row. Prefer concrete tokens (paths,
symbols, env vars) over prose. Keep identifiers verbatim.

**Size rule — split an over-large directory `AGENTS.md` file-based.** pi
auto-injects a directory `AGENTS.md` on every turn when cwd sits at/below it, so
an over-large directory `AGENTS.md` is not supported. Split it file-based: a row
exceeding the length threshold promotes to a per-file `<File>.AGENTS.md`
sidecar carrying that file's full detail (including every `See change:`). The
sidecar is pull-only — its name is not `AGENTS.md`, so pi never auto-injects it
— yet it stays search-indexed (`agents` doc_type). The directory `AGENTS.md`
keeps a one-line summary plus a `→ see `<File>.AGENTS.md`` pointer. Rows within
the threshold stay verbatim (lossless).

## Finding docs (READ discipline)

`kb_*` tools are faster and cheaper than raw search — they return a one-line
purpose + key exports per file, not raw bytes. **This fires on the ACTION, not
the intent** — before you `grep`/`rg` for a symbol, `cat`/read a file to learn
what it does, or chase an import, the kb call goes first. It fires **even
mid-task when you already know the file**; knowing the file does not exempt you.
When your reflex is the left column, run the right column instead:

| You're about to… | Do this FIRST instead |
|---|---|
| `grep -rn "SymbolName" src/` — find where a fn / type / const lives | `kb_search --doc-type agents "SymbolName"` — tree indexes key exports per file |
| `grep -rn "feature\|topic" src/` — how does X work / where's X handled | `kb_search "feature topic"` |
| `cat` / read a file just to learn its purpose before editing | `kb agents <path>` — one-line purpose + exports + change history |
| chase imports / callers across files | `kb_neighbors <path\|heading>` |
| read one doc section in full | `kb_get <path> <section>` |

**Fall-through (explicit):** if the kb call returns nothing relevant, `rg` /
source read is allowed — then add the missing directory `AGENTS.md` row per the
WRITE discipline. kb does NOT replace grep; it goes first.

<!-- dox-check -->
## Pull request check for `AGENTS.md` rows

Which files need a row: files in a directory that has an `AGENTS.md`. Files in the repository root need none, and files
in an existing directory without an `AGENTS.md` need none until it gets one; never add them to this file. A new source
directory gets its own `AGENTS.md`. Without the `kb_*` tools, search with `rg` and read the files directly.

`.github/workflows/dox.yml` reports on a pull request: a changed file whose row was not updated, a deleted file that still
has a row, and in `src/` also a new file without a row, a new directory without an `AGENTS.md`, and a new row that
names a missing file. It does not ask for changes to `pom.xml` rows. With `--mode warn` in the workflow it only reports, with `--mode fail` it fails the pull request.
Run it before you push: `python3 .github/scripts/check-dox.py --base origin/develop` (`origin/master` in a repository
without `develop`).

Rows still right after the change? End a commit message with an empty line and then this line:
`Dox-Unchanged: <reason>`
It counts for every unchanged row of the pull request, so read them all first.

## Why

This change is part of the multi-module feature: **karaf45-jakarta-runtime**

### Master Feature Context
> Batch position 3 of 4. `karaf45-jakarta-spike` has the verdict `GO`; the scope comes from its findings.

## Why

Karaf 4.4 does not run on JDK 25, so the Karaf runtime of JUDO is limited to Java 21. Karaf 4.5 supports both. It runs on Java 21, which lets JUDO move the container first and the JDK later.

Karaf 4.5 uses Jakarta EE. Inside one container a bundle that uses `javax.ws.rs` or `javax.servlet` cannot work with services of the `jakarta` packages. Libraries, runtime, generators and application code therefore have to move together.

## What Changes

- **BREAKING**: Karaf 4.4.7 and 4.4.8 become 4.5.1, still on Java 21.
- **BREAKING**: REST, servlet and JAXB move from `javax.*` to `jakarta.*` in runtime, generators and templates. All other `javax` packages stay, because Karaf 4.5 and the libraries still work with them.
- CXF moves to 4.2.5, Jetty to 12, Jackson to 2.23.1. CXF 4 has no Karaf support any more, so JUDO maintains its own feature file and five classes.
- **BREAKING**: a new major version. Karaf 4.4 and the `javax` line get no more fixes after the switch.
- A migration guide for custom operations, interceptors and hand-written REST code.

## Capabilities

### New Capabilities
- `jakarta-karaf-runtime`: running JUDO applications on Karaf 4.5 with Jakarta APIs.

### Modified Capabilities
None at master level.

## Impact

- **19 modules** need real changes. Most work: `judo-platform`, `judo-runtime-core`, `cxf-jaxrs-application-manager`.
- **20 modules** only need the conversion script, for their integration tests.
- **Applications**: regenerate, and convert custom code that uses `javax` APIs.
- `judo-documentation` gets the migration guide; two of its pages show `javax.ws.rs` code.
- **`standalone-guice-runtime`** uses the same `judo-runtime-core` and moves to Jakarta too. Its application jars are rebuilt, or converted with Eclipse Transformer. Decided on 2026-12-30.
- **Out of scope**: JDK 25, removing Karaf, Spring Boot 4, the lightweight Karaf services (`karaf-web`, `karaf-light`).


### Module-Specific Context (judo-meta-jcl)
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
| `osgi-itest/` | pom | Pax Exam 4.13.5 tests in Apache Karaf 4.4.7. `JclModelLoadITest` verifies bundle loading and service registration. |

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
- **Pax Exam 4.13.5** + **Apache Karaf 4.4.7** — OSGi integration testing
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


## What Changes

Changes specific to `judo-meta-jcl` as part of the karaf45-jakarta-runtime feature.
See design.md and tasks.md for implementation details.

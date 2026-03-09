# judo-meta-jcl

The **JUDO Computed Language (JCL)** metamodel defines a typed expression and statement language used within the JUDO platform. JCL extends [JQL (JUDO Query Language)](https://github.com/BlackBeltTechnology/judo-meta-jql) by adding imperative constructs — variable declarations, control flow (if/else, for, while), CRUD operations (create, delete, unset), and object navigation/manipulation.

This project is packaged as an **Eclipse plugin** with features and update sites, but can also be used **standalone** or within a standard **OSGi container** (without Eclipse).

## Architecture Overview

The project follows a layered architecture typical of Xtext-based DSL projects: a core grammar and model layer, a separate OSGi packaging layer for non-Eclipse usage, and an IDE layer for Eclipse editor integration.

```mermaid
graph TD
    subgraph "Core Layer"
        GRAMMAR["JclDsl.xtext<br/>(Grammar Definition)"]
        MWE2["GenerateJclDsl.mwe2<br/>(Code Generator Workflow)"]
        MODEL["model/<br/>(Eclipse Plugin)"]
    end

    subgraph "Packaging Layer"
        OSGI["osgi/<br/>(OSGi Bundle)"]
        FEATURE["feature/<br/>(Eclipse Feature)"]
        SITE["site/<br/>(P2 Update Site)"]
    end

    subgraph "IDE Layer"
        IDE_COMMON["ide/ide-common/<br/>(Scope Providers)"]
        IDE_UI["ide/ui/<br/>(Editor UI)"]
        IDE_FEATURE["ide/feature/<br/>(IDE Feature)"]
    end

    subgraph "Testing"
        MODEL_TEST["model-test/<br/>(JUnit 5 + Xtend)"]
        OSGI_ITEST["osgi-itest/<br/>(Pax Exam + Karaf)"]
    end

    GRAMMAR --> MWE2
    MWE2 --> MODEL
    MODEL --> OSGI
    MODEL --> FEATURE
    FEATURE --> SITE
    MODEL --> IDE_COMMON
    IDE_COMMON --> IDE_UI
    IDE_UI --> IDE_FEATURE
    MODEL_TEST -.->|tests| MODEL
    OSGI_ITEST -.->|tests| OSGI
```

## Modules

| Module | Type | Description |
|--------|------|-------------|
| `model/` | eclipse-plugin | Core JCL grammar (Xtext), Ecore metamodel, runtime parser, validator, scope provider, and code generator. Generated code lives in `src/main/xtext-gen/` and `xtend-gen/`. |
| `model-test/` | pom | JUnit 5 unit tests for DSL parsing and validation using Xtext test extensions and Xtend test expressions. |
| `osgi/` | bundle | Repackages the model plugin as a standalone OSGi bundle with `JclDslModelBundleTracker` for automatic model loading from bundle headers. |
| `osgi-itest/` | pom | Integration tests that spin up an Apache Karaf container via Pax Exam to verify the OSGi bundle loads and registers correctly. |
| `feature/` | eclipse-feature | Eclipse feature packaging the model plugin for P2 installation. |
| `site/` | eclipse-repository | Eclipse Update Site — compiles all built versions as a P2 repository for distribution. |
| `ide/` | pom (parent) | Parent for IDE modules: `ide-common/` (shared scope providers) and `ui/` (content assist, labels, outline, quickfix). |

## Parsing and Validation Pipeline

When JCL source code is parsed, it flows through the following pipeline from input text to a validated AST:

```mermaid
sequenceDiagram
    participant Client
    participant JclParser
    participant StandaloneSetup
    participant ANTLR as ANTLR Parser<br/>(Generated)
    participant Validator as JclDslValidator

    Client->>JclParser: parseString(jclAction)
    JclParser->>StandaloneSetup: initialize Guice injector (once)
    StandaloneSetup-->>JclParser: Injector
    JclParser->>JclParser: create XtextResourceSet
    JclParser->>ANTLR: parse input to EMF model
    ANTLR-->>JclParser: XtextResource with JclAction tree
    JclParser->>Validator: validate (noDanglingNavigation, etc.)
    Validator-->>JclParser: diagnostics
    alt Errors found
        JclParser-->>Client: throw JclParseException
    else No errors
        JclParser-->>Client: JclAction (AST root)
    end
```

## Key Classes and Components

```mermaid
classDiagram
    class JclParser {
        -Injector injector
        +parseFile(File) JclAction
        +parseStream(InputStream) JclAction
        +parseString(String) JclAction
        +loadJclFromFile(File) XtextResource
        +loadJclFromString(String, URI) XtextResource
    }

    class JclParseException {
        -EList~Diagnostic~ errors
        +getErrors() EList~Diagnostic~
    }

    class JclDslValidator {
        +noDanglingNavigation(ExtendedCall)
    }

    class JclDslScopeProvider {
    }

    class JclDslRuntimeModule {
        +bindIValueConverterService() Class
    }

    class JclDslGenerator {
        +doGenerate(Resource, IFileSystemAccess2, IGeneratorContext)
    }

    class JclDslModelBundleTracker {
        -BundleTrackerManager bundleTrackerManager
        -Map registrations
        +activate(ComponentContext)
        +deactivate(ComponentContext)
    }

    JclParser ..> JclParseException : throws
    JclParser ..> JclDslRuntimeModule : uses injector from
    JclDslValidator --|> AbstractJclDslValidator
    JclDslScopeProvider --|> AbstractJclDslScopeProvider
    JclDslRuntimeModule --|> AbstractJclDslRuntimeModule
```

## External Dependencies

```mermaid
graph LR
    subgraph "External Frameworks"
        XTEXT["Xtext 2.39.0<br/>(DSL Framework)"]
        EMF["Eclipse EMF<br/>(Modeling Framework)"]
        GUICE["Google Guice<br/>(Dependency Injection)"]
        OSGI_FW["OSGi 7.0.0<br/>(Module System)"]
        ANTLR["ANTLR<br/>(Parser Generator)"]
    end

    subgraph "JUDO Dependencies"
        JQL["judo-meta-jql<br/>(Query Language)"]
    end

    subgraph "judo-meta-jcl"
        MODEL_MOD["model"]
        OSGI_MOD["osgi"]
    end

    MODEL_MOD --> XTEXT
    MODEL_MOD --> EMF
    MODEL_MOD --> GUICE
    MODEL_MOD --> ANTLR
    MODEL_MOD --> JQL
    OSGI_MOD --> OSGI_FW
    OSGI_MOD --> MODEL_MOD
```

## Version Policy

This project bridges two versioning worlds — Maven and Eclipse use different conventions:

| Convention | Snapshot Format | Example |
|------------|----------------|---------|
| Maven | `1.0.0-SNAPSHOT` | Standard Maven snapshot |
| Eclipse / OSGi | `1.0.0.qualifier` | Tycho replaces `.qualifier` at build time |

The **Tycho versions plugin** automatically aligns both version schemes during every build. In CI, the version is computed dynamically: for example, if `pom.xml` declares `1.0.1-SNAPSHOT` and the build runs on the `develop` branch at the 40th commit, the resolved version becomes `1.0.1.develop_40`.

## Compilation

### Prerequisites

- **Java 21** JDK
- **Maven 3.5.4+** (or use the included Maven wrapper `./mvnw`)

### Building

```bash
# Full build (compile + test + package)
./mvnw clean install

# Build without tests
./mvnw clean install -DskipTests
```

The build uses **Tycho** to produce Eclipse-compatible plugin artifacts alongside standard Maven JARs.

### Maven Settings

The project depends on non-public artifacts hosted on the BlackBelt Nexus repository. Configure your Maven `settings.xml` (or use the `.maven.xml` template in the project root):

```xml
<servers>
    <server>
        <id>blackbelt-nexus-mirror</id>
        <username>${env.BLACKBELT_NEXUS_USERNAME}</username>
        <password>${env.BLACKBELT_NEXUS_PASSWORD}</password>
    </server>
</servers>

<mirrors>
    <mirror>
        <id>blackbelt-nexus-mirror</id>
        <name>blackbelt-nexus-mirror</name>
        <url>https://nexus.blackbelt.cloud/repository/maven</url>
        <mirrorOf>central</mirrorOf>
    </mirror>
</mirrors>
```

### Maven Profiles

| Profile | Purpose |
|---------|---------|
| `modules` | **Active by default.** Includes all submodules. Disable it to run Maven commands on the parent POM only. |
| `sign-artifacts` | GPG-signs all artifacts. Requires GPG keyname and passphrase in `settings.xml`. |
| `release-dummy` | Test deployment — deploys artifacts to `/tmp`. |
| `release-judong` | Releases Maven artifacts to BlackBelt Nexus (`blackbelt-nexus-distribution`). |
| `release-central` | Releases to Maven Central via Sonatype OSSRH. Requires `sign-artifacts` profile and Sonatype credentials. |
| `generate-github-asciidoc-diagrams` | Generates architecture diagrams for GitHub documentation. |
| `update-source-code-license` | Updates EPL v2 license headers across all source files. |

### Code Generation in Eclipse

To regenerate the Ecore model and Xtext artifacts inside Eclipse, run the MWE2 workflow:

> **Run As > MWE2 Workflow:** `hu.blackbelt.judo.meta.jcl.model` project → `src/workflow/generateModel.mwe2`

> **Note:** The Xtend, Xtext, MWE, and MWE2 Eclipse features must be installed.

## Installation in Eclipse

Install the JCL metamodel and editor via the Eclipse P2 update site:

1. Go to **Help > Install New Software**
2. Add the update site URL from the [GitHub releases page](https://github.com/BlackBeltTechnology/judo-meta-jcl/releases), or point to an uncompressed release ZIP
3. Select the JCL feature and complete the installation

The installation includes the metamodel and the default JCL editor UI.

### Eclipse Development Setup

To import the project for development, the following Eclipse plugins are required:

- **m2e** (Maven integration)
- **Modeling Tools** (EMF, Xtext, Xtend)

Alternatively, use the prebuilt JUDO Eclipse distribution.

## PGP Key Management

GPG signing is required for releases to Maven Central. See the [Sonatype PGP documentation](https://central.sonatype.org/pages/working-with-pgp-signatures.html) for the full guide.

### Generate Keys (in Docker)

```bash
docker run -it maven:3.5.4-jdk-8 /bin/bash
gpg --gen-key
```

### Export Keys for CI

```bash
# Export secret key (use as $GPG_KEYS_SECRETKEYS)
gpg -a --export-secret-keys <EMAIL> | base64 -w 0

# Export owner trust (use as $KEYS_OWNERTRUST)
gpg --export-ownertrust | base64 -w 0

# Upload to keyserver
gpg --keyserver hkp://keyserver.ubuntu.com --send-keys <FINGERPRINT>
```

### Import Keys

```bash
export GPG_TTY=$(tty)
echo "$GPG_KEYS_SECRETKEYS" | base64 --decode | gpg --import --batch
echo "$KEYS_OWNERTRUST" | base64 --decode | gpg --import-ownertrust
```

> **Note:** GnuPG >= 2.1 is required. Ensure `GPG_TTY` is set to a real TTY device (`GPG_TTY=$(tty)`), not just `/dev/tty`.

## Release Process

Releases are managed by CI. Every commit produces a versioned artifact based on the branch name. When a version is ready for release, the CI pipeline:

1. Strips the `-SNAPSHOT` suffix
2. Builds and deploys the release artifacts
3. Increments the minor version number for the next development cycle

> **Important:** No commits should be pushed while a release is in progress.

## Troubleshooting

### JUnit Tests in Eclipse

Tycho does not automatically add JUnit to the classpath. The workaround is to include JUnit 5 as a `Required-Bundle` in the MANIFEST.MF:

```xml
<classpathentry kind="con" path="org.eclipse.jdt.junit.JUNIT_CONTAINER/5"/>
```

See [Eclipse Bug 534587](https://bugs.eclipse.org/bugs/show_bug.cgi?id=534587) for details.

### Lombok Compatibility

Tycho does not support Lombok annotation processing directly ([lombok#285](https://github.com/rzwitserloot/lombok/issues/285)). As a workaround, Lombok is not used in Eclipse plugin modules — all code in those modules uses generated or hand-written Java.

### Tycho Repository References

Tycho versions 1.4.0 and below do not handle `<repository>` references inside site definitions. All referenced plugin sites must be added manually. See [Eclipse Bug 453708](https://bugs.eclipse.org/bugs/show_bug.cgi?id=453708).

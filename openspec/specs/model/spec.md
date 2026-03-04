# model Specification

## Purpose

The `model` module is the core of judo-meta-jcl. It defines the JCL (JUDO Computed Language) grammar using Xtext, generates an Ecore metamodel and ANTLR parser, and provides a standalone runtime parser (`JclParser`) for parsing JCL source into an EMF-based AST.

## Architecture

The module is an Eclipse plugin (`eclipse-plugin` packaging) organized into several packages:

- **Grammar** (`JclDsl.xtext`) — Xtext grammar extending JQL, defining JclAction, statements (Declaration, IfStatement, ForStatement, WhileStatement, ReturnStatement, UnsetStatement, DeleteStatement, CreateStatement, Block, ExtendedCall), and expressions (JclExpression, JclAssignable).
- **Runtime** (`hu.blackbelt.judo.meta.jcl.runtime`) — `JclParser` (standalone parser entry point) and `JclParseException` (error reporting with diagnostics list).
- **Validation** (`hu.blackbelt.judo.meta.jcl.validation`) — `JclDslValidator` with custom validation rules.
- **Scoping** (`hu.blackbelt.judo.meta.jcl.scoping`) — `JclDslScopeProvider` for symbol resolution.
- **Generator** (`hu.blackbelt.judo.meta.jcl.generator`) — `JclDslGenerator` (currently a no-op stub).
- **Runtime Module** (`hu.blackbelt.judo.meta.jcl`) — `JclDslRuntimeModule` (Guice bindings, binds `JqlTerminalConverters`), `JclDslStandaloneSetup` (injector initialization).
- **Resource** (`hu.blackbelt.judo.meta.jcl.jcldsl.util`) — `JcldslResourceFactoryImpl` and `JcldslResourceImpl` for XMI serialization.
- **Code Generation** (`hu.blackbelt.judo.meta.jclinternal`) — `GenerateJclDsl.mwe2` MWE2 workflow producing parser, serializer, validator stubs, and Ecore model classes.

Generated code lives in `src/main/xtext-gen/` (Xtext artifacts) and `xtend-gen/` (compiled Xtend).

## Requirements

### Requirement: JCL grammar SHALL extend JQL

The JCL grammar (`JclDsl.xtext`) SHALL extend the JQL grammar (`hu.blackbelt.judo.meta.jql.JqlDsl`), inheriting expression syntax, navigation, and terminal rules.

#### Scenario: Grammar inheritance
- **GIVEN** the JclDsl.xtext grammar file
- **WHEN** the grammar is parsed by Xtext
- **THEN** all JQL rules (expressions, navigation, operators) are available in JCL

### Requirement: JclParser SHALL parse JCL source from multiple input types

The `JclParser` class SHALL provide methods to parse JCL from files, input streams, and strings, returning a `JclAction` AST root.

#### Scenario: Parse from string
- **GIVEN** a valid JCL string (e.g., `var Integer x = 1`)
- **WHEN** `JclParser.parseString(jclAction)` is called
- **THEN** a `JclAction` object is returned containing the parsed AST

#### Scenario: Parse from file
- **GIVEN** a file containing valid JCL source
- **WHEN** `JclParser.parseFile(file)` is called
- **THEN** a `JclAction` object is returned

#### Scenario: Parse error handling
- **GIVEN** an invalid JCL string with syntax errors
- **WHEN** `JclParser.parseString(jclAction)` is called
- **THEN** a `JclParseException` is thrown containing the list of `Diagnostic` errors

### Requirement: JclParser SHALL use a singleton Guice injector

The `JclParser` SHALL initialize the Xtext standalone setup and Guice injector lazily as a singleton, reusing it across all parse calls.

#### Scenario: Injector reuse
- **GIVEN** multiple calls to `JclParser.parseString()`
- **WHEN** the parser is invoked repeatedly
- **THEN** the same Guice injector instance is reused

### Requirement: Validator SHALL detect dangling navigation

The `JclDslValidator` SHALL report an error when an `ExtendedCall` is a pure navigation expression (no operation call) without an assignment.

#### Scenario: Dangling navigation detected
- **GIVEN** a JCL expression like `self.name` used as a standalone statement (no assignment, no method call)
- **WHEN** the validator checks the `ExtendedCall`
- **THEN** a "Dangling navigation" error is reported on the `EXTENDED_CALL__REFERENCE` feature

### Requirement: Grammar SHALL support imperative statements

The grammar SHALL define the following statement types: `Declaration`, `ExtendedCall`, `ReturnStatement`, `UnsetStatement`, `DeleteStatement`, `CreateStatement`, `Block`, `IfStatement`, `ForStatement`, `WhileStatement`.

#### Scenario: Variable declaration
- **WHEN** parsing `var Integer x = 5`
- **THEN** a `Declaration` node is created with type `Integer`, name `x`, and initializer value `5`

#### Scenario: Create statement
- **WHEN** parsing `new MyType(field1 = value1, field2 = value2)`
- **THEN** a `CreateStatement` node is created with type `MyType` and `CreateParameter` entries for each field

#### Scenario: Control flow
- **WHEN** parsing `if (condition) { statement1 } else { statement2 }`
- **THEN** an `IfStatement` node is created with condition expression and both branches

#### Scenario: For loop
- **WHEN** parsing `for (item in collection) { body }`
- **THEN** a `ForStatement` node is created with iterator variable, collection reference, and body

### Requirement: Runtime module SHALL bind JQL terminal converters

The `JclDslRuntimeModule` SHALL bind `IValueConverterService` to `JqlTerminalConverters` from the JQL project, ensuring JCL shares terminal conversion rules with JQL.

#### Scenario: Terminal converter binding
- **GIVEN** the JCL runtime module is loaded
- **WHEN** the Guice injector resolves `IValueConverterService`
- **THEN** an instance of `JqlTerminalConverters` is returned

### Requirement: ANTLR parser SHALL be case-insensitive

The MWE2 workflow SHALL configure the ANTLR parser generator with `ignoreCase = true`, making JCL keywords case-insensitive.

#### Scenario: Case-insensitive keywords
- **GIVEN** JCL source using mixed-case keywords (e.g., `VAR`, `Var`, `var`)
- **WHEN** the source is parsed
- **THEN** all case variants are accepted as valid keywords

### Requirement: MWE2 workflow SHALL generate complete Xtext artifacts

The `GenerateJclDsl.mwe2` workflow SHALL generate: grammar access, EMF model classes, serializer, resource factory, ANTLR parser, validator stubs, builder, generator, and content assist.

#### Scenario: Code generation
- **GIVEN** the JclDsl.xtext grammar
- **WHEN** `./mvnw -pl model generate-sources` is run
- **THEN** all generated artifacts are written to `src/main/xtext-gen/` and are compilable

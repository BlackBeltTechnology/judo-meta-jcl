# model-test Specification

## Purpose

The `model-test` module provides unit tests for the JCL grammar parsing and validation. It verifies that JCL source strings are correctly parsed into the expected AST structure using Xtext's testing infrastructure with JUnit 5 and Xtend.

## Architecture

- **`JclDslParsingTest.xtend`** — Main test class containing all parsing test cases. Uses `@ExtendWith(InjectionExtension)` and `@InjectWith(JclDslInjectorProvider)` for Xtext test injection. Injects `ParseHelper<JclAction>` for parsing JCL strings.
- **`JclDslInjectorProvider.java`** — Custom `IInjectorProvider` and `IRegistryConfigurator` that creates a Guice injector with a `RuntimeModule` binding the test classloader.
- **Test resources** — `sample.jcl`, `sample.psmjcl`, `test.jcl.xmi` in `src/test/resources/`.

Helper methods: `parseStatement(String)` wraps input in a JclAction context, `parse(String)` parses raw JCL, `validate(String)` parses and returns validation diagnostics.

## Requirements

### Requirement: Parsing tests SHALL cover all JCL statement types

The test suite SHALL include parsing tests for every statement type defined in the grammar.

#### Scenario: Parse comments
- **GIVEN** JCL source containing single-line (`//`) and multi-line (`/* */`) comments
- **WHEN** the source is parsed
- **THEN** parsing succeeds without errors and comments are ignored in the AST

#### Scenario: Parse declarations
- **GIVEN** JCL source with variable declarations (e.g., `var Integer x = 5`)
- **WHEN** the source is parsed
- **THEN** a `Declaration` node is created with correct type, name, and initializer

#### Scenario: Parse assignments
- **GIVEN** JCL source with assignment expressions (e.g., `x = 5`, `x += 1`, `x -= 2`)
- **WHEN** the source is parsed
- **THEN** an `ExtendedCall` node is created with the correct assignment operator

#### Scenario: Parse create statements
- **GIVEN** JCL source with `new Type(field = value)` syntax
- **WHEN** the source is parsed
- **THEN** a `CreateStatement` node is created with correct type and parameters

#### Scenario: Parse control flow
- **GIVEN** JCL source with `if`, `for`, `while` statements
- **WHEN** the source is parsed
- **THEN** corresponding AST nodes are created with correct structure

#### Scenario: Parse return statements
- **GIVEN** JCL source with `return` and `return expression`
- **WHEN** the source is parsed
- **THEN** a `ReturnStatement` node is created, optionally with expression

#### Scenario: Parse immutability modifiers
- **GIVEN** JCL source with `mutable` and `immutable` modifiers
- **WHEN** the source is parsed
- **THEN** the declaration reflects the correct mutability setting

### Requirement: Test injector SHALL provide isolated Xtext environment

The `JclDslInjectorProvider` SHALL create an isolated Guice injector for tests, with the test classloader bound, and SHALL support registry save/restore via `IRegistryConfigurator`.

#### Scenario: Injector isolation
- **GIVEN** a test class annotated with `@InjectWith(JclDslInjectorProvider)`
- **WHEN** the test runs
- **THEN** the injector provides a properly configured `ParseHelper<JclAction>` that can parse JCL strings

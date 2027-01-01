# AGENTS.md — `model-test/src/test/java/hu/blackbelt/judo/meta/jcl/tests`

Xtext parser tests and test injector for the JCL DSL. Tests run with `@InjectWith(JclDslInjectorProvider)`.

| File | Purpose |
| --- | --- |
| `JclDslInjectorProvider.java` | Xtext test injector. `getInjector()` creates the injector once via `internalCreateInjector()`, which wraps `JclDslStandaloneSetup` and overrides `createRuntimeModule()`. Static block calls `GlobalRegistries.initializeDefaults()`. |
| `JclDslParsingTest.xtend` | Xtext parser tests, one per statement kind: `declaration`, `assignment`, `createStatement`, `ifStatement`, `forStatement`, `returnNew`, `testSpawn`. `noErrors(EObject)` asserts a parse result has no errors. `comment()` only parses and asserts nothing. |

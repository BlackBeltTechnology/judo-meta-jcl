# AGENTS.md — `model-test/src/test/java/hu/blackbelt/judo/meta/jcl/tests`

Xtext parser tests and test injector for the JCL DSL. Tests run with `@InjectWith(JclDslInjectorProvider)`.

| File | Purpose |
| --- | --- |
| `JclDslInjectorProvider.java` | Xtext test injector. `getInjector()` creates the injector once via `internalCreateInjector()`, which subclasses `JclDslStandaloneSetup` and overrides its `createInjector()` to use `createRuntimeModule()`. Static block calls `GlobalRegistries.initializeDefaults()`. |
| `JclDslParsingTest.xtend` | Xtext parser tests for statements, calls, blocks, immutability and `as` casts; none for while loops. `noErrors(EObject)` asserts a parse result has no errors. `comment`, `deleteStatement` and `unsetStatement` parse without checking errors. |

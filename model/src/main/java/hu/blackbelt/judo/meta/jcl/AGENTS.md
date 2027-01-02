# AGENTS.md — `model/src/main/java/hu/blackbelt/judo/meta/jcl`

Xtext grammar and generated-language bootstrap for the JCL DSL (`hu.blackbelt.judo.meta.jcl.JclDsl`). Extends the JQL grammar. Generated Java goes to `xtext-gen`, not here.

| File | Purpose |
| --- | --- |
| `JclDsl.xtext` | JCL grammar; imports `hu.blackbelt.judo.meta.jql.JqlDsl`. Rules: `JclAction`, `Feature`, `FeatureHead`, `CallParameter`, `Statement`, `Block`, `Declaration`, `IfStatement`, `ForStatement`, `WhileStatement`, `ReturnStatement`, `CreateStatement`, `MultiCreate`, `CreateParameter`. |
| `JclDslRuntimeModule.xtend` | Guice runtime module. Overrides `bindIValueConverterService()` to bind `JqlTerminalConverters`. |
| `JclDslStandaloneSetup.xtend` | Standalone setup. Static `doSetup()` creates the injector and registers EMF types. |

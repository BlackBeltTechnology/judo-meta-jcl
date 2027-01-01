# AGENTS.md — `model/src/main/java/hu/blackbelt/judo/meta/jclinternal`

Build-time code generation for the JCL DSL: MWE2 workflow and Xtext project layout.

| File | Purpose |
| --- | --- |
| `GenerateJclDsl.mwe2` | MWE2 workflow. Sets `rootPath = ".."`, `modelDir = "model/model"`, `javaGenPath = "model/src/main/xtext-gen"`. In `JclXtextProjectConfig` enables only the `eclipsePlugin` subproject (`hu.blackbelt.judo.meta.jcl.ide.ui`, root `ide/ui`); the `StandardProjectConfig` block enables `runtime`. |
| `JclXtextProjectConfig.java` | `StandardProjectConfig` subclass. Puts the generic IDE under `ide/ide-common` and the Eclipse plugin under `ide/ui`, both in `xtext-gen`. Other names fall back to super. |

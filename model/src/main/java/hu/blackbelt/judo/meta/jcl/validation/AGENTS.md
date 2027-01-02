# AGENTS.md — `model/src/main/java/hu/blackbelt/judo/meta/jcl/validation`

Xtext validator for the JCL DSL.

| File | Purpose |
| --- | --- |
| `JclDslValidator.xtend` | `@Check noDanglingNavigation(ExtendedCall)`: reports "Dangling navigation" when `call.right` is null and the last feature of the navigation has no `call`. |

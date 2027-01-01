# AGENTS.md — `model/src/main/java/hu/blackbelt/judo/meta/jcl/runtime`

Runtime API for parsing JCL text into `JclAction` trees. Used outside Xtext.

| File | Purpose |
| --- | --- |
| `JclParseException.java` | Unchecked `RuntimeException` carrying EMF `Diagnostic` list via `getErrors()`. Thrown by `JclParser.parseString` on parse errors. |
| `JclParser.java` | `parseFile`, `parseStream`, `parseString` return a copied `JclAction` or null when the input has no content. `loadJclFrom*` wrap IO errors in `IllegalStateException`. `parseString(null)` throws NPE: `loadJclFromString` returns null and `parseString` calls `resource.getErrors()`. |

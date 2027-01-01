# AGENTS.md — `osgi/src/main/java/hu/blackbelt/judo/meta/jcl/osgi`

OSGi extender for JCL models. Loads models from bundles that declare a `JclDsl-Models` header.

| File | Purpose |
| --- | --- |
| `JclDslModelBundleTracker.java` | Registers `JclDslModel` services from bundle headers `JclDsl-Models` (params `NAME`, `file`). Errors during load are logged; only `IOException` and `JclDslValidationException` are caught. A missing `file` param is passed to `getEntry`; if that yields null, `.openStream()` throws an NPE that is not caught here. |

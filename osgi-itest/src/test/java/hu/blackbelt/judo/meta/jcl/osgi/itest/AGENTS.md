# AGENTS.md — `osgi-itest/src/test/java/hu/blackbelt/judo/meta/jcl/osgi/itest`

Pax Exam OSGi integration tests for the JCL bundle, run in Karaf.

| File | Purpose |
| --- | --- |
| `JclModelLoadITest.java` | Pax Exam test. `config()` installs `jcl.osgi` and `jql.osgi` bundles. `testCreateModel` parses `var integer i = 2 * 2` and loads it as `JclDslModel`. `testBundleActive` checks that `jcl.osgi` is `ACTIVE`. |
| `KarafFeatureProvider.java` | Pax Exam helper: `karafConfig`, `configureVmOptions`, `getOsgiService`, `getFreePort`, `sleepOrTimeout`. `KARAF_VERSION` `4.3.3` is only the fallback for the `karafVersion` property; the build passes 4.5.1. `getFreePort` releases the port before it is used, so the port can be taken again. |

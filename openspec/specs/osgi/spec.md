# osgi Specification

## Purpose

The `osgi` module repackages the JCL model as a standalone OSGi bundle, enabling use in non-Eclipse OSGi containers (e.g., Apache Karaf). It provides automatic discovery and registration of JCL models from bundle manifest headers via `JclDslModelBundleTracker`.

## Architecture

- **`JclDslModelBundleTracker`** — An OSGi Declarative Services `@Component` (immediate = true) that tracks bundles containing JCL models.
  - Maintains `Map<String, ServiceRegistration<JclDslModel>> jclModelRegistrations` for active service registrations.
  - Maintains `Map<String, JclDslModel> jclModels` as a cache of loaded models.
  - Uses `BundleTrackerManager` (injected via `@Reference`) to register callbacks.
- **`JclDslBundlePredicate`** (inner class) — Implements `Predicate<Bundle>`, tests for the `JclDsl-Models` manifest header.
- **`JclDslRegisterCallback`** (inner class) — Implements `BundleCallback.accept(Bundle)`, loads JCL models from bundle entries using `JclDslModel.loadJclDslModel()` and registers them as OSGi services.
- **`JclDslUnregisterCallback`** (inner class) — Implements `BundleCallback.accept(Bundle)`, unregisters JCL model services when bundles are removed.

The module uses Apache Felix `maven-bundle-plugin` for packaging and exports all `hu.blackbelt.judo.meta.jcl.*` packages.

## Requirements

### Requirement: Bundle tracker SHALL discover JCL models from manifest headers

The `JclDslModelBundleTracker` SHALL scan installed bundles for the `JclDsl-Models` manifest header and automatically load any JCL models referenced by that header.

#### Scenario: Bundle with JCL model detected
- **GIVEN** an OSGi bundle with manifest header `JclDsl-Models: model.jcl`
- **WHEN** the bundle is installed and started
- **THEN** `JclDslBundlePredicate` returns true and `JclDslRegisterCallback` loads the model

#### Scenario: Bundle without JCL model ignored
- **GIVEN** an OSGi bundle without the `JclDsl-Models` manifest header
- **WHEN** the bundle is installed
- **THEN** `JclDslBundlePredicate` returns false and no model loading is attempted

### Requirement: Loaded models SHALL be registered as OSGi services

When a JCL model is loaded from a bundle, it SHALL be registered as a `JclDslModel` service in the OSGi service registry.

#### Scenario: Model service registration
- **GIVEN** a bundle with a valid JCL model in the `JclDsl-Models` header
- **WHEN** the model is successfully loaded via `JclDslModel.loadJclDslModel()`
- **THEN** a `ServiceRegistration<JclDslModel>` is created and stored in `jclModelRegistrations`

### Requirement: Bundle removal SHALL unregister model services

When a bundle containing JCL models is stopped or uninstalled, the `JclDslUnregisterCallback` SHALL unregister the corresponding `JclDslModel` services.

#### Scenario: Bundle removal cleanup
- **GIVEN** a bundle with registered JCL model services
- **WHEN** the bundle is stopped
- **THEN** all `ServiceRegistration` entries for that bundle are unregistered and removed from the cache

### Requirement: Component lifecycle SHALL manage tracker registration

The `@Activate` method SHALL register bundle callbacks with the `BundleTrackerManager`, and `@Deactivate` SHALL unregister them.

#### Scenario: Component activation
- **GIVEN** the OSGi container starts the `JclDslModelBundleTracker` component
- **WHEN** `activate(ComponentContext)` is called
- **THEN** register and unregister callbacks are registered with `BundleTrackerManager`

#### Scenario: Component deactivation
- **GIVEN** the component is active with registered callbacks
- **WHEN** `deactivate(ComponentContext)` is called
- **THEN** all callbacks are unregistered from `BundleTrackerManager`

### Requirement: Bundle SHALL export all JCL model packages

The OSGi bundle SHALL export all `hu.blackbelt.judo.meta.jcl.*` packages so they are accessible to other bundles in the container.

#### Scenario: Package visibility
- **GIVEN** another OSGi bundle importing `hu.blackbelt.judo.meta.jcl.runtime`
- **WHEN** the JCL OSGi bundle is installed
- **THEN** the `JclParser` and `JclParseException` classes are accessible

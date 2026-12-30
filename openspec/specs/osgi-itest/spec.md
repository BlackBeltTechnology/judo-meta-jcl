# osgi-itest Specification

## Purpose

The `osgi-itest` module provides integration tests that verify the JCL OSGi bundle loads correctly and its services register properly within a real OSGi container (Apache Karaf), using the Pax Exam testing framework.

## Architecture

- **`JclModelLoadITest.java`** — Main integration test class that runs inside a Pax Exam-provisioned Karaf container. Verifies bundle activation and service availability.
- **`KarafFeatureProvider.java`** — Provides Karaf feature repository URLs and feature names for Pax Exam container provisioning.
- **Container:** Apache Karaf 4.4.7 with Pax Exam 4.13.5 as the test driver.

## Requirements

### Requirement: JCL OSGi bundle SHALL activate in Karaf

The JCL OSGi bundle SHALL start successfully in an Apache Karaf 4.5.1 container with all required dependencies resolved.

#### Scenario: Bundle activation
- **GIVEN** an Apache Karaf 4.5.1 container provisioned with JCL bundle and its dependencies
- **WHEN** the container starts
- **THEN** the `hu.blackbelt.judo.meta.jcl` bundle reaches the ACTIVE state

### Requirement: JCL model services SHALL be available in the service registry

After bundle activation, the `JclDslModel`-related services SHALL be discoverable via the OSGi service registry.

#### Scenario: Service lookup
- **GIVEN** the JCL OSGi bundle is active in Karaf
- **WHEN** the test queries the OSGi service registry
- **THEN** the expected JCL services are present and functional

### Requirement: Integration tests SHALL run in an isolated Karaf container

Each test execution SHALL provision a fresh Karaf container via Pax Exam, ensuring test isolation.

#### Scenario: Container provisioning
- **GIVEN** the `osgi-itest` module is built with `./mvnw -pl osgi-itest verify`
- **WHEN** Pax Exam provisions the container
- **THEN** a Karaf instance is created with all features from `KarafFeatureProvider` installed

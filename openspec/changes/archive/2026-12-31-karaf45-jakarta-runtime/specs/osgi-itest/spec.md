## MODIFIED Requirements

### Requirement: JCL OSGi bundle SHALL activate in Karaf

The JCL OSGi bundle SHALL start successfully in an Apache Karaf 4.5.1 container with all required dependencies resolved.

#### Scenario: Bundle activation
- **GIVEN** an Apache Karaf 4.5.1 container provisioned with JCL bundle and its dependencies
- **WHEN** the container starts
- **THEN** the `hu.blackbelt.judo.meta.jcl` bundle reaches the ACTIVE state

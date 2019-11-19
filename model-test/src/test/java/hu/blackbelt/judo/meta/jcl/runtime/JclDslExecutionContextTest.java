package hu.blackbelt.judo.meta.jcl.runtime;

import hu.blackbelt.judo.meta.jcl.jcldsl.support.JclDslModelResourceSupport;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.Resource;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static hu.blackbelt.judo.meta.jcl.jcldsl.support.JclDslModelResourceSupport.jclDslModelResourceSupportBuilder;

class JclDslExecutionContextTest {

    @Test
    @DisplayName("Create Jcl model with builder pattern")
    void testJclReflectiveCreated() throws Exception {

        String createdSourceModelName = "urn:jcl.judo-meta-jcl";

        JclDslModelResourceSupport jclModelSupport = jclDslModelResourceSupportBuilder()
                .uri(URI.createFileURI(createdSourceModelName))
                .build();

        // Build model here
    }
}
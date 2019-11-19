package hu.blackbelt.judo.meta.jcl.runtime;

import hu.blackbelt.judo.meta.jcl.jcldsl.runtime.JclDslModel;
import hu.blackbelt.judo.meta.jcl.jcldsl.support.JclDslModelResourceSupport;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.Iterator;
import java.util.Optional;

import static hu.blackbelt.judo.meta.jcl.jcldsl.runtime.JclDslModel.LoadArguments.jclDslLoadArgumentsBuilder;
import static hu.blackbelt.judo.meta.jcl.jcldsl.runtime.JclDslModel.loadJclDslModel;


public class JclDslModelLoaderTest {

    static Logger log = LoggerFactory.getLogger(JclDslModelLoaderTest.class);
	
    @Test
    @DisplayName("Load Jcl Model")
    void loadJclModel() throws IOException, JclDslModel.JclDslValidationException {
        JclDslModel jclModel = loadJclDslModel(jclDslLoadArgumentsBuilder()
                .uri(URI.createFileURI(new File("src/test/model/test.jcl.xmi").getAbsolutePath()))
                .name("test"));

        for (Iterator<EObject> i = jclModel.getResourceSet().getResource(jclModel.getUri(), false).getAllContents(); i.hasNext(); ) {
            log.info(i.next().toString());
        }
    }
}
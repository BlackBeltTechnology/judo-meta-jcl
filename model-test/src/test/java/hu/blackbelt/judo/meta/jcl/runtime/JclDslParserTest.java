package hu.blackbelt.judo.meta.jcl.runtime;

import com.google.common.collect.ImmutableMap;
import hu.blackbelt.judo.meta.jcl.jcldsl.BinaryOperation;
import hu.blackbelt.judo.meta.jcl.jcldsl.JclExpression;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.emf.ecore.xmi.XMIResource;
import org.eclipse.emf.ecore.xmi.impl.XMIResourceImpl;
import org.eclipse.xtext.resource.XtextResource;
import org.eclipse.xtext.util.CancelIndicator;
import org.eclipse.xtext.validation.CheckMode;
import org.eclipse.xtext.validation.IResourceValidator;
import org.eclipse.xtext.validation.Issue;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

public class JclDslParserTest {

    Logger log = LoggerFactory.getLogger(JclDslParserTest.class);
    private JclParser parser;

    private static final String TEST_EXPRESSION = "self.quantity * self.unitPrice * (1 - self.discount)";

    @BeforeEach
    public void setUp() {
        parser = new JclParser();
    }

    @AfterEach
    public void tearDown() {
        parser = null;
    }

    private void validateResource(final XtextResource loaded) {
        final IResourceValidator validator = loaded.getResourceServiceProvider().getResourceValidator();
        final List<Issue> issues = validator.validate(loaded, CheckMode.ALL, CancelIndicator.NullImpl);

        Assertions.assertTrue(issues.isEmpty());

        Resource resource = new XMIResourceImpl(URI.createFileURI("target/classes/sample-jcl-" + UUID.randomUUID() + ".model"));
        resource.getContents().addAll(EcoreUtil.copyAll(loaded.getContents()));
        try {
            resource.save(ImmutableMap.of(XMIResource.OPTION_ENCODING, "UTF-8"));
        } catch (IOException ex) {
            log.error("Unable to save JCL model", ex);
        }
    }

    private void validateExpression(final JclExpression jclExpression) {
        Assertions.assertTrue(jclExpression instanceof BinaryOperation);
    }

    @Test
    public void testLoadFile() {
        final XtextResource sample = parser.loadJclFromFile(new File( "src/test/model/sample.jcl"));
        validateResource(sample);
    }

    @Test
    public void testLoadStream() {
        final XtextResource sample = parser.loadJclFromStream(new ByteArrayInputStream(TEST_EXPRESSION.getBytes()), URI.createURI("urn:testLoadString"));
        validateResource(sample);
    }

    @Test
    public void testLoadString() {
        final XtextResource sample = parser.loadJclFromString(TEST_EXPRESSION, URI.createURI("urn:testLoadStream"));
        validateResource(sample);
    }

    @Test
    public void testParseFile() {
        final JclExpression jclExpression = parser.parseFile(new File("src/test/model/sample.jcl"));
        validateExpression(jclExpression);
    }

    @Test
    public void testParseStream() {
        final JclExpression jclExpression = parser.parseStream(new ByteArrayInputStream(TEST_EXPRESSION.getBytes()));
        validateExpression(jclExpression);
    }

    @Test
    public void testParseString() {
        final JclExpression jclExpression = parser.parseString(TEST_EXPRESSION);
        validateExpression(jclExpression);
    }

}

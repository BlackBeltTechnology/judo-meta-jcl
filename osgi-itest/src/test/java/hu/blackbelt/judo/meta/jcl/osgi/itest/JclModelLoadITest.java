package hu.blackbelt.judo.meta.jcl.osgi.itest;

/*-
 * #%L
 * Judo :: Jcl :: Model :: OSGi :: Integration Test
 * %%
 * Copyright (C) 2018 - 2022 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import static hu.blackbelt.judo.meta.jcl.jcldsl.runtime.JclDslModel.LoadArguments.jclDslLoadArgumentsBuilder;
import static hu.blackbelt.judo.meta.jcl.osgi.itest.KarafFeatureProvider.karafConfig;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.ops4j.pax.exam.CoreOptions.maven;
import static org.ops4j.pax.exam.CoreOptions.mavenBundle;
import static org.ops4j.pax.exam.OptionUtils.combine;
import static org.ops4j.pax.swissbox.core.BundleUtils.getBundle;

import java.io.ByteArrayInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.util.Iterator;
import java.util.UUID;

import javax.inject.Inject;

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.emf.ecore.xmi.XMIResource;
import org.eclipse.emf.ecore.xmi.impl.XMIResourceImpl;
import org.eclipse.xtext.resource.IResourceFactory;
import org.eclipse.xtext.resource.XtextResource;
import org.eclipse.xtext.resource.XtextResourceSet;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.ops4j.pax.exam.Configuration;
import org.ops4j.pax.exam.Option;
import org.ops4j.pax.exam.junit.PaxExam;
import org.ops4j.pax.exam.spi.reactors.ExamReactorStrategy;
import org.ops4j.pax.exam.spi.reactors.PerClass;
import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.osgi.service.log.LogService;

import com.google.common.collect.ImmutableMap;
import com.google.inject.Injector;

import hu.blackbelt.judo.meta.jcl.JclDslStandaloneSetupGenerated;
import hu.blackbelt.judo.meta.jcl.jcldsl.Declaration;
import hu.blackbelt.judo.meta.jcl.jcldsl.JclAction;
import hu.blackbelt.judo.meta.jcl.jcldsl.JclExpression;
import hu.blackbelt.judo.meta.jcl.jcldsl.runtime.JclDslModel;
import hu.blackbelt.judo.meta.jcl.jcldsl.runtime.JclDslModel.JclDslValidationException;
import hu.blackbelt.judo.meta.jql.jqldsl.BinaryOperation;
import hu.blackbelt.judo.meta.jql.jqldsl.JqlExpression;
import hu.blackbelt.osgi.utils.osgi.api.BundleTrackerManager;

@RunWith(PaxExam.class)
@ExamReactorStrategy(PerClass.class)
public class JclModelLoadITest {

    public static final String HU_BLACKBELT_JUDO_META_JCL_OSGI = "hu.blackbelt.judo.meta.jcl.osgi";

    @Inject
    LogService log;

    @Inject
    protected BundleTrackerManager bundleTrackerManager;

    @Inject
    BundleContext bundleContext;

    @Configuration
    public Option[] config() throws FileNotFoundException, MalformedURLException {

        return combine(karafConfig(this.getClass()),
                mavenBundle(maven().groupId("hu.blackbelt.judo.meta").artifactId("hu.blackbelt.judo.meta.jcl.osgi")
                        .versionAsInProject()),
                mavenBundle(maven().groupId("hu.blackbelt.judo.meta").artifactId("hu.blackbelt.judo.meta.jql.osgi")
                        .versionAsInProject()));
    }

    @Test
    public void testCreateModel() throws IOException, JclDslValidationException {
        String jclString = "var integer i = 2 * 2";
        URI uri = URI.createURI("urn:" + UUID.randomUUID());
        Injector injector = new JclDslStandaloneSetupGenerated().createInjectorAndDoEMFRegistration();
        Resource.Factory.Registry.INSTANCE.getContentTypeToFactoryMap().put("jcl",
                injector.getInstance(IResourceFactory.class));
        XtextResource jclResource = (XtextResource) injector.getInstance(XtextResourceSet.class)
                .createResource(uri, "jcl");
        InputStream in = new ByteArrayInputStream(jclString.getBytes("UTF-8"));
        jclResource.load(in, injector.getInstance(XtextResourceSet.class).getLoadOptions());
        Iterator<EObject> iterator = jclResource.getContents().iterator();
        JclAction action = (JclAction) iterator.next();
        Declaration declaration = (Declaration) action.getStatements().get(0);
        JqlExpression jqlExpression = (JqlExpression) ((JclExpression)declaration.getRight()).getExpression();
        assertTrue(jqlExpression instanceof BinaryOperation);
        JclDslModel jclDslModel = JclDslModel.loadJclDslModel(jclDslLoadArgumentsBuilder()
         .uri(uri)
         .resourceSet(jclResource.getResourceSet())
         .name("test")
         .build());
        Resource output = new XMIResourceImpl(URI.createFileURI("target/classes/sample-jcl-" + UUID.randomUUID() + ".model"));
        output.getContents().addAll(EcoreUtil.copyAll(jclDslModel.getResource().getContents()));
        output.save(ImmutableMap.of(XMIResource.OPTION_ENCODING, "UTF-8"));
    }

    @Test
    public void testBundleActive() {
        assertNotNull(getBundle(bundleContext, HU_BLACKBELT_JUDO_META_JCL_OSGI));
        assertEquals(Bundle.ACTIVE, getBundle(bundleContext, HU_BLACKBELT_JUDO_META_JCL_OSGI).getState());
    }
}

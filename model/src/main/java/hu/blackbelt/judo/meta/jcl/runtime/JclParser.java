package hu.blackbelt.judo.meta.jcl.runtime;

/*-
 * #%L
 * Judo :: Jcl :: Model :: Eclipse plugin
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

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.Resource.Diagnostic;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.xtext.resource.IResourceFactory;
import org.eclipse.xtext.resource.XtextResource;
import org.eclipse.xtext.resource.XtextResourceSet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.inject.Injector;

import hu.blackbelt.judo.meta.jcl.JclDslStandaloneSetupGenerated;
import hu.blackbelt.judo.meta.jcl.jcldsl.JclAction;

public class JclParser {

    private static final Logger log = LoggerFactory.getLogger(JclParser.class);

    public static final String JCL_CONTENT_TYPE = "jcl";
    private static Injector injectorInstance;

    private static synchronized Injector injector() {
        if (injectorInstance == null) {
            final long startTs = System.currentTimeMillis();
            injectorInstance = new JclDslStandaloneSetupGenerated().createInjectorAndDoEMFRegistration();
            Resource.Factory.Registry.INSTANCE.getContentTypeToFactoryMap().put(JCL_CONTENT_TYPE,
                    injectorInstance.getInstance(IResourceFactory.class));
            log.trace("Initialized XText for JCL in {} ms", (System.currentTimeMillis() - startTs));
        }
        return injectorInstance;
    }

    public XtextResource loadJclFromFile(final File jclFile) {
        final long startTs = System.currentTimeMillis();
        try {
            final XtextResourceSet xtextResourceSet =  injector().getInstance(XtextResourceSet.class);
            final XtextResource jclResource = (XtextResource) xtextResourceSet
                    .createResource(URI.createFileURI(jclFile.getAbsolutePath()), JCL_CONTENT_TYPE);
            jclResource.load(new FileInputStream(jclFile),
                    injector().getInstance(XtextResourceSet.class).getLoadOptions());

            return jclResource;
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to parse JCL", ex);
        } finally {
            log.trace("Loaded JCL from file in {} ms", (System.currentTimeMillis() - startTs));
        }
    }

    public XtextResource loadJclFromStream(final InputStream stream, final URI resourceUri) {
        final long startTs = System.currentTimeMillis();
        try {
            final XtextResourceSet xtextResourceSet = injector().getInstance(XtextResourceSet.class);
            final XtextResource jclResource = (XtextResource) xtextResourceSet
                    .createResource(resourceUri, JCL_CONTENT_TYPE);
            jclResource.load(stream, injector().getInstance(XtextResourceSet.class).getLoadOptions());

            return jclResource;
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to parse JCL", ex);
        } finally {
            log.trace("Loaded JCL stream in {} ms", (System.currentTimeMillis() - startTs));
        }
    }

    public XtextResource loadJclFromString(final String jclAction, final URI resourceUri) {
        final long startTs = System.currentTimeMillis();
        if (jclAction == null) {
            return null;
        }

        if (log.isDebugEnabled()) {
            log.trace("Parsing JCL Action: {}", jclAction);
        }

        try {
            final XtextResourceSet xtextResourceSet = injector().getInstance(XtextResourceSet.class);
            final XtextResource jclResource = (XtextResource) xtextResourceSet
                    .createResource(resourceUri, JCL_CONTENT_TYPE);
            final InputStream in = new ByteArrayInputStream(jclAction.getBytes("UTF-8"));
            Map<Object, Object> defaultLoadOptions = injector().getInstance(XtextResourceSet.class).getLoadOptions();
            HashMap<Object, Object> loadOptions = new HashMap<>(defaultLoadOptions);
            loadOptions.put(XtextResource.OPTION_ENCODING,  "UTF-8");
            jclResource.load(in, loadOptions);

            return jclResource;
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to parse JCL", ex);
        } finally {
            log.trace("Loaded JCL string in {} ms", (System.currentTimeMillis() - startTs));
        }
    }

    public JclAction parseFile(final File jclFile) {
        final Iterator<EObject> iterator = loadJclFromFile(jclFile).getContents().iterator();
        if (iterator.hasNext()) {
            return (JclAction) EcoreUtil.copy(iterator.next());
        } else {
            return null;
        }
    }

    public JclAction parseStream(final InputStream stream) {
        return parseStream(stream, URI.createURI("urn:" + UUID.randomUUID()));
    }

    public JclAction parseStream(final InputStream stream, final URI resourceUri) {
        final Iterator<EObject> iterator = loadJclFromStream(stream, resourceUri).getContents().iterator();
        if (iterator.hasNext()) {
            return (JclAction) EcoreUtil.copy(iterator.next());
        } else {
            return null;
        }
    }

    public JclAction parseString(String jclAction) {
        return parseString(jclAction, URI.createURI("urn:" + UUID.randomUUID()));
    }

    public JclAction parseString(String jclAction, URI resourceUri) {
        XtextResource resource = loadJclFromString(jclAction, resourceUri);
        EList<Diagnostic> errors = resource.getErrors();
        if (!errors.isEmpty()) {
            throw new JclParseException(jclAction, errors);
        }
        Iterator<EObject> iterator = resource.getContents().iterator();
        if (iterator.hasNext()) {
            return (JclAction) EcoreUtil.copy(iterator.next());
        } else {
            return null;
        }
    }
}

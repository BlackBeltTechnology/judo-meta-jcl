package hu.blackbelt.judo.meta.jcl.runtime;

import com.google.inject.Injector;
import hu.blackbelt.judo.meta.jcl.JclDslStandaloneSetupGenerated;
import hu.blackbelt.judo.meta.jcl.jcldsl.JclExpression;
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

import java.io.*;
import java.util.Iterator;
import java.util.UUID;

public class JclParser {

    private static final Logger log = LoggerFactory.getLogger(JclParser.class);

    public static final String JCLSCRIPT_CONTENT_TYPE = "jcl";
    private static Injector injectorInstance;

    private static Injector injector() {
        if (injectorInstance == null) {
            final long startTs = System.currentTimeMillis();
            injectorInstance = new JclDslStandaloneSetupGenerated().createInjectorAndDoEMFRegistration();
            Resource.Factory.Registry.INSTANCE.getContentTypeToFactoryMap().put(JCLSCRIPT_CONTENT_TYPE,
                    injectorInstance.getInstance(IResourceFactory.class));
            log.trace("Initialized XText for JCL in {} ms", (System.currentTimeMillis() - startTs));
        }
        return injectorInstance;
    }

    public XtextResource loadJclFromFile(final File jclFile) {
        final long startTs = System.currentTimeMillis();
        try {
            final XtextResource jclResource = (XtextResource) injector().getInstance(XtextResourceSet.class)
                    .createResource(URI.createFileURI(jclFile.getAbsolutePath()), JCLSCRIPT_CONTENT_TYPE);
            jclResource.load(new FileInputStream(jclFile),
                    injector().getInstance(XtextResourceSet.class).getLoadOptions());

            return jclResource;
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to parse JclExpression", ex);
        } finally {
            log.trace("Loaded JCL from file in {} ms", (System.currentTimeMillis() - startTs));
        }
    }

    public XtextResource loadJclFromStream(final InputStream stream, final URI resourceUri) {
        final long startTs = System.currentTimeMillis();
        try {
            final XtextResource jclResource = (XtextResource) injector().getInstance(XtextResourceSet.class)
                    .createResource(resourceUri, JCLSCRIPT_CONTENT_TYPE);
            jclResource.load(stream, injector().getInstance(XtextResourceSet.class).getLoadOptions());

            return jclResource;
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to parse JclExpression", ex);
        } finally {
            log.trace("Loaded JCL stream in {} ms", (System.currentTimeMillis() - startTs));
        }
    }

    public XtextResource loadJclFromString(final String jclExpression, final URI resourceUri) {
        final long startTs = System.currentTimeMillis();
        if (jclExpression == null) {
            return null;
        }

        if (log.isDebugEnabled()) {
            log.trace("Parsing JclExpression: {}", jclExpression);
        }

        try {
            final XtextResource jclResource = (XtextResource) injector().getInstance(XtextResourceSet.class)
                    .createResource(resourceUri, JCLSCRIPT_CONTENT_TYPE);
            final InputStream in = new ByteArrayInputStream(jclExpression.getBytes("UTF-8"));
            jclResource.load(in, injector().getInstance(XtextResourceSet.class).getLoadOptions());

            return jclResource;
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to parse JclExpression", ex);
        } finally {
            log.trace("Loaded JCL string in {} ms", (System.currentTimeMillis() - startTs));
        }
    }

    public JclExpression parseFile(final File jclFile) {
        // get first entry of jclResource (root JclExpression)
        final Iterator<EObject> iterator = loadJclFromFile(jclFile).getContents().iterator();
        if (iterator.hasNext()) {
            return (JclExpression) EcoreUtil.copy(iterator.next());
        } else {
            return null;
        }
    }

    public JclExpression parseStream(final InputStream stream) {
        return parseStream(stream, URI.createURI("urn:" + UUID.randomUUID()));
    }

    public JclExpression parseStream(final InputStream stream, final URI resourceUri) {
        // get first entry of jclResource (root JclExpression)
        final Iterator<EObject> iterator = loadJclFromStream(stream, resourceUri).getContents().iterator();
        if (iterator.hasNext()) {
            return (JclExpression) EcoreUtil.copy(iterator.next());
        } else {
            return null;
        }
    }

    public JclExpression parseString(final String jclExpression) {
        return parseString(jclExpression, URI.createURI("urn:" + UUID.randomUUID()));
    }

    public JclExpression parseString(final String jclExpression, final URI resourceUri) {
        XtextResource resource = loadJclFromString(jclExpression, resourceUri);
        EList<Diagnostic> errors = resource.getErrors();
        if (!errors.isEmpty()) {
            throw new JclParseException(jclExpression, errors);
        }
        Iterator<EObject> iterator = resource.getContents().iterator();
        if (iterator.hasNext()) {
            return (JclExpression) EcoreUtil.copy(iterator.next());
        } else {
            return null;
        }
    }
}

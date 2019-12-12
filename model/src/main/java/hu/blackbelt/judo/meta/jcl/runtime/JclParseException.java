package hu.blackbelt.judo.meta.jcl.runtime;

import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.ecore.resource.Resource.Diagnostic;

public class JclParseException extends RuntimeException {

    private final EList<Diagnostic> errors;

    public JclParseException(String jclAction, EList<Diagnostic> errors) {
        super("Error parsing JCL action: \n" + jclAction + "\n " + errors.toString());
        this.errors = errors;
    }

    public EList<Diagnostic> getErrors() {
        return errors;
    }

}

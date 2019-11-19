package hu.blackbelt.judo.meta.jcl.runtime;

import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.ecore.resource.Resource.Diagnostic;

public class JclParseException extends RuntimeException {

    private final EList<Diagnostic> errors;

    public JclParseException(String jclExpression, EList<Diagnostic> errors) {
        super("Error parsing JCL expression (" + jclExpression + "): " + errors.toString());
        this.errors = errors;
    }

    public EList<Diagnostic> getErrors() {
        return errors;
    }

}

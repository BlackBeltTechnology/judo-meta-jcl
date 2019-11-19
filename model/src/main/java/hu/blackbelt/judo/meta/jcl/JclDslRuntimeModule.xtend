package hu.blackbelt.judo.meta.jcl

import hu.blackbelt.judo.meta.jcl.runtime.JclTerminalConverters
import org.eclipse.xtext.conversion.IValueConverterService

/**
 * Use this class to register components to be used at runtime / without the Equinox extension registry.
 */
class JclDslRuntimeModule extends AbstractJclDslRuntimeModule {
    
    override Class<? extends IValueConverterService> bindIValueConverterService() {
        return typeof(JclTerminalConverters)
    }
    
}

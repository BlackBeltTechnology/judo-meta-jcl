package hu.blackbelt.judo.meta.jcl.tests

import com.google.inject.Inject
import hu.blackbelt.judo.meta.jcl.jcldsl.JclExpression
import org.eclipse.xtext.testing.InjectWith
import org.eclipse.xtext.testing.extensions.InjectionExtension
import org.eclipse.xtext.testing.util.ParseHelper
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.^extension.ExtendWith
import hu.blackbelt.judo.meta.jcl.jcldsl.Assignment

@ExtendWith(InjectionExtension)
@InjectWith(JclDslInjectorProvider)
class JclDslParsingTest {
	@Inject
	ParseHelper<JclExpression> parseHelper
	
	@Test
	def void comment() {
		parseHelper.parse('''
			// single line comment
			a = 1
			/* multi
			line
			comment*/
			'''		
		)
	}
	
	@Test
	def void loadModel() {
		val result = parseHelper.parse("a = 1/2") as Assignment
		Assertions.assertNotNull(result)
		val errors = result.eResource.errors
		Assertions.assertTrue(errors.isEmpty, '''Unexpected errors: «errors.join(", ")»''')
	}
}

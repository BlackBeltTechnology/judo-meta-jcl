package hu.blackbelt.judo.meta.jcl.tests

import com.google.inject.Inject
import hu.blackbelt.judo.meta.jcl.jcldsl.Assignment
import hu.blackbelt.judo.meta.jcl.jcldsl.Block
import hu.blackbelt.judo.meta.jcl.jcldsl.Declaration
import hu.blackbelt.judo.meta.jcl.jcldsl.JclAction
import hu.blackbelt.judo.meta.jcl.jcldsl.Statement
import hu.blackbelt.judo.meta.jql.jqldsl.NavigationExpression
import org.eclipse.xtext.testing.InjectWith
import org.eclipse.xtext.testing.extensions.InjectionExtension
import org.eclipse.xtext.testing.util.ParseHelper
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.^extension.ExtendWith

import static extension org.junit.jupiter.api.Assertions.*

@ExtendWith(InjectionExtension)
@InjectWith(JclDslInjectorProvider)
class JclDslParsingTest {
	@Inject
	ParseHelper<JclAction> parseHelper
	
	@Test
	def void comment() {
		'''
			// single line comment
			a = 1
			/* multi
			line
			comment*/
			'''.parse		
	}
	
	@Test
	def void declaration() {
		val declaration = "var integer min".parseStatement as Declaration
		"min".assertEquals(declaration.name)
		"integer".assertEquals(declaration.type.name)
		val multi = "var Product[] products".parseStatement as Declaration
		multi.multi.assertTrue
		
	}
	
	@Test
	def void assignment() {
		val assignDeclaration = "var integer max := 10".parseStatement as Declaration
		val simpleAssign = "max := 20".parseStatement
		val reAssign = "min := max".parseStatement as Assignment
		val multi = '''
			var model::entities::Product[] products := model::entities::Product
		'''.parseStatement as Declaration
		multi.name.assertEquals("products")
		multi.multi.assertTrue
		"Product".assertEquals((multi.right as NavigationExpression).base.name)
		}
	
	@Test
	def void block() {
		var block = "{ 'My first block' | }".parse;
		block = "{ 'My first block' | var integer max }".parse
		var action ='''
			{ "My first block" | 
				var integer max := 10
				var model::types::integer min := 10 * max
				
				{ "My second block" | }
				
				{ 
					max := 20
					min := max
				}
			}
		'''.parse
		var block1 = action.statements.get(0) as Block
		"My first block".assertEquals(block1.title)
		var action1 = block1.action
		assertEquals(4, action1.statements.size())
		var declaration1 = action1.statements.get(0) as Declaration
		assertEquals("integer", declaration1.type.name)
		var declaration2 = action1.statements.get(1) as Declaration
		assertEquals(2, declaration2.type.namespaceElements.size)
		var block2 = action1.statements.get(2) as Block
		assertEquals("My second block", block2.title)
		assertNull(block2.action);
	}
	
	@Test
	def void loadModel() {
		val result = parseHelper.parse("var integer min")
		Assertions.assertNotNull(result)
		val errors = result.eResource.errors
		assertTrue(errors.isEmpty, '''Unexpected errors: «errors.join(", ")»''')
	}
	
	@Test
	def void ifStatement() {
		val simpleIf = "if (a < 2) a := a + 1".parseStatement
		val blockIf = "if (b) { c := true }".parseStatement
		val simpleElse = '''
		if (a < 2) {
			a := a+1
			b := b-1
		} else b := b+1
		'''.parseStatement		
	}
	
	@Test
	def void forStatement() {
		var simpleFor = "for (ref in references) ref.attr := 'value'".parseStatement
		assertNotNull(simpleFor)
		val errors = simpleFor.eResource.errors
		assertTrue(errors.isEmpty, '''Unexpected errors: «errors.join(", ")»''')
		
	}
	
	def Statement parseStatement(CharSequence s) {
		s.parse.statements.get(0)
	}
	
	def JclAction parse(CharSequence s) {
		parseHelper.parse(s);
	}
}

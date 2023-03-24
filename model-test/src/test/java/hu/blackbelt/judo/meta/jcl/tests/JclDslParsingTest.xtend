package hu.blackbelt.judo.meta.jcl.tests

import com.google.inject.Inject
import hu.blackbelt.judo.meta.jcl.jcldsl.Block
import hu.blackbelt.judo.meta.jcl.jcldsl.CreateStatement
import hu.blackbelt.judo.meta.jcl.jcldsl.Declaration
import hu.blackbelt.judo.meta.jcl.jcldsl.ExtendedCall
import hu.blackbelt.judo.meta.jcl.jcldsl.JclAction
import hu.blackbelt.judo.meta.jcl.jcldsl.JclExpression
import hu.blackbelt.judo.meta.jcl.jcldsl.JclFeature
import hu.blackbelt.judo.meta.jcl.jcldsl.MultiCreate
import hu.blackbelt.judo.meta.jcl.jcldsl.ReturnStatement
import hu.blackbelt.judo.meta.jcl.jcldsl.Statement
import hu.blackbelt.judo.meta.jql.jqldsl.DateLiteral
import hu.blackbelt.judo.meta.jql.jqldsl.NavigationExpression
import hu.blackbelt.judo.meta.jql.jqldsl.StringLiteral
import hu.blackbelt.judo.meta.jql.jqldsl.TimestampLiteral
import java.util.List
import org.eclipse.emf.ecore.EObject
import org.eclipse.xtext.resource.XtextResource
import org.eclipse.xtext.testing.InjectWith
import org.eclipse.xtext.testing.extensions.InjectionExtension
import org.eclipse.xtext.testing.util.ParseHelper
import org.eclipse.xtext.util.CancelIndicator
import org.eclipse.xtext.validation.CheckMode
import org.eclipse.xtext.validation.Issue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.^extension.ExtendWith

import static extension org.junit.jupiter.api.Assertions.*
import hu.blackbelt.judo.meta.jql.jqldsl.TimeLiteral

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
        "integer".assertEquals(declaration.type.QName.name)
        val multi = "var Product[] products".parseStatement as Declaration
        multi.multi.assertTrue

    }

    @Test
    def void assignment() {
        val assignDeclaration = "var integer max = 2 * 2".parseStatement as Declaration
        assignDeclaration.noErrors
        val simpleAssign = "max = 20".parseStatement
        simpleAssign.noErrors
        val reAssign = "min = max".parseStatement as ExtendedCall
        reAssign.noErrors
        val multi = '''
            var model::entities::Product[] products = model::entities::Product
        '''.parseStatement as Declaration
        multi.name.assertEquals("products")
        multi.multi.assertTrue
        "Product".assertEquals(((multi.right as JclExpression).expression as NavigationExpression).QName.name)
        val memberAssign = "person.sibling.name = 'John Doe'".parseStatement as ExtendedCall
//        "person".assertEquals(memberAssign.reference.base.name)
        "John Doe".assertEquals(((memberAssign.right as JclExpression).expression as StringLiteral).value)
    }

    @Test
    def void assignTemporal(){
        val assignDate = "var Date date = `2019-08-08`".parseStatement as Declaration
        assignDate.noErrors
        "2019-08-08".assertEquals(((assignDate.right as JclExpression).expression as DateLiteral).value)

        val assignTimestamp = "var Timestamp date = `2019-08-08T12:31:41+01:22`".parseStatement as Declaration
        assignTimestamp.noErrors
        "2019-08-08T12:31:41+01:22".assertEquals(((assignTimestamp.right as JclExpression).expression as TimestampLiteral).value)

        val assignTime = "var Time time = `12:31:41.233`".parseStatement as Declaration
        assignTime.noErrors
        "12:31:41.233".assertEquals(((assignTime.right as JclExpression).expression as TimeLiteral).value)

    }

    @Test
    def void assignOperation() {
        var op = "var boolean x = valami.operation(new Other(2)).a < 4".parseStatement
        op.noErrors
    }

    @Test
    def void createStatement() {
        val standaloneCreate = "new demo::services::CommentInfo(text = 'commentTextValue')".parseStatement as CreateStatement
        standaloneCreate.noErrors
        val declarationCreate = "var Person person = new Person ( name = 'John Doe', age = '20' )".
            parseStatement as Declaration
        declarationCreate.noErrors
        "person".assertEquals(declarationCreate.name)
        val createStatement = declarationCreate.right as CreateStatement
        "Person".assertEquals(createStatement.type.name)
        2.assertEquals(createStatement.assignments.size)
        assertNull(createStatement.value)
        val createInCreate = "var Person p = new Person (other = new Other())".parseStatement
        createInCreate.noErrors
    }

    @Test
    def void createStatementMultiContainment() {
        val createInCreate = "var Person p = new Person (other = new Other[] { new Other( name = 'Other1' ), new Other( name = 'Other2', age = (2+2) ) })".parseStatement
        createInCreate.noErrors
        var simpleMultiCreate = "var Person[] ps = new Person[] { }".parseStatement
        simpleMultiCreate.noErrors
    }

    @Test
    def void removeStatement() {
        val simpleAdd = "person.children -= child".parseStatement as ExtendedCall
        "person".assertEquals((simpleAdd.reference as NavigationExpression).QName.name)
        "children".assertEquals((simpleAdd.reference as NavigationExpression).features.get(0).name)
        "child".assertEquals(((simpleAdd.right as JclExpression).expression as NavigationExpression).QName.name)
    }

    @Test
    def void deleteStatement() {
        val simpleDelete = "delete person".parseStatement
        val qualifiedDelete = "delete model::entities::Product".parseStatement
    }

    @Test
    def void unsetStatement() {
        var statement = "unset product.category".parseStatement
    }


    @Test
    def void block() {
        var block = "{ 'My first block' | }".parseStatement as Block;
        "My first block".assertEquals(block.title)
        block = "{ 'My first block' | var integer max }".parseStatement as Block
        "My first block".assertEquals(block.title)
        1.assertEquals(block.action.statements.size)
        var action = '''
            { "My first block" |
                var integer max = 10
                var model::types::integer min = 10 * max

                { "My second block" | }

                {
                    max = 20
                    min = max
                }
            }
        '''.parse
        var block1 = action.statements.get(0) as Block
        "My first block".assertEquals(block1.title)
        var action1 = block1.action
        assertEquals(4, action1.statements.size())
        var declaration1 = action1.statements.get(0) as Declaration
        assertEquals("integer", declaration1.type.QName.name)
        var declaration2 = action1.statements.get(1) as Declaration
        assertEquals(2, declaration2.type.QName.namespaceElements.size)
        var block2 = action1.statements.get(2) as Block
        assertEquals("My second block", block2.title)
        block2.action.statements.empty.assertTrue
    }

    @Test
    def void loadModel() {
        val result = parseHelper.parse("var integer min")
        result.noErrors
    }

    @Test
    def void ifStatement() {
        val simpleIf = "if (a < 2) a = a + 1".parseStatement
        simpleIf.noErrors
        val simpleIfElse = "if (a < 2) a = a + 1 else if (a == 1) a = 2 else a = 3 ".parseStatement
        simpleIfElse.noErrors
        val blockIf = "if (b) { c = true }".parseStatement
        blockIf.noErrors
        val simpleElse = '''
            if (a < 2) {
                a = a+1
                b = b-1
            } else b = b+1
        '''.parseStatement
        simpleElse.noErrors
    }

    @Test
    def void forStatement() {
        var simpleFor = "for (ref in references) ref.attr = 'value'".parseStatement
        simpleFor.noErrors
    }

    @Test
    def void qualifiedCallStatement() {
        val simpleCall = "onObject.operation()".parseStatement as ExtendedCall
        simpleCall.noErrors
        var feature = (simpleCall.reference as NavigationExpression).features.get(0) as JclFeature
        "operation".assertEquals(feature.name)
        val singleParam = "anObject.operation(20)".parseStatement as ExtendedCall
        singleParam.noErrors
        val createParam = "anObject.operation(new IntegerWrapper(20))".parseStatement as ExtendedCall
        createParam.noErrors
        val twoParam = "anObject.operation(1)".parseStatement as ExtendedCall
        twoParam.noErrors
        val mixedParam = "anObject.operation(x < 2).op(new Person(name = 'John Doe', other = new Other()))".
            parseStatement as ExtendedCall
        mixedParam.noErrors
        val chainedCall = "onObject.operation().stuff.op2()".parseStatement as ExtendedCall
        chainedCall.noErrors
        val functionOperation = "demo::pack::A.operation(new Boolean(Person!sort()!head().age < 22))".
            parseStatement as ExtendedCall
        functionOperation.noErrors
    }

    @Test
    def void unqualifiedCall() {
        val simpleCall = "this.operation()".parseStatement as Statement
        simpleCall.noErrors
        val chainedCall = "this.operation().valami()".parseStatement as Statement
        chainedCall.noErrors
        val assignment = "a = this.operation()".parseStatement as Statement
        assignment.noErrors
        val operationLeft = "this.a() = this.operation()".parseStatement as Statement
        operationLeft.noErrors
        val operationLeftStatic = "demo.a(new Person('John')) = demo.operation(20)".parseStatement as Statement
        operationLeftStatic.noErrors
        val dangling = "this.operation().something".parseStatement as Statement
        dangling.validate.empty.assertFalse
    }

    @Test
    def void lambdaCall() {
        val filter = '''
            var integer a =
                self.Product
                    !filter(
                        p | p.a <
                            p.operation().op2(new pack::B(q = 1)).attr)
                    !count()
        '''.parseStatement
        filter.noErrors
    }

    @Test
    def void returnVar() {
        var result = '''
            var integer a = 0
            return a
        '''.parseStatement
        result.noErrors
        result = '''
            var integer a = 0;
            return a;
        '''.parseStatement
        result.noErrors
    }

    @Test
    def void returnNew() {
        val result = '''
            return new demo::Person(name = 'John', nickName = 'Johnny')
        '''.parseStatement as ReturnStatement
        result.noErrors
        assertTrue(result.expression instanceof CreateStatement)

        val multi = '''
            return new demo::Person[] { new demo::Person(name = 'John', nickName = 'Johnny') };
        '''.parseStatement as ReturnStatement
        result.noErrors
        assertTrue(multi.expression instanceof MultiCreate)

    }

    @Test
    def void immutable() {
        var s1 = 'var immutable entities::Student s = new immutable Student()'.parseStatement
        s1.noErrors
        var s2 = 'var entities::Student s = course.student'.parseStatement
        s2.noErrors
        var s3 = 'var immutable entities::Student s = immutable (mutable course).student'.parseStatement
        s3.noErrors
        var s4 = "(course).name = 'courseName'".parse
        s4.noErrors
        var s5 = '''
         var northwind::services::ProductInfo product = new northwind::services::ProductInfo()
         var immutable northwind::services::ProductInfo p = (immutable product)
         var immutable northwind::services::CategoryInfo c = immutable (mutable p).category
         (mutable course).name = 'courseName'
        '''.parse
        s5.noErrors
        var s6 = '''
         for (p in (immutable products)) { }
        '''.parse
        s6.noErrors
        var s7 = '''
         (mutable products.categories) += cat
        '''.parse
        s7.noErrors
    }

    @Test
    def void testSpawn() {
        var s1 = 'var entities::Student s = person as entities::Student'.parse
        s1.noErrors
        var s2 = 'var entities::Student s = mutable input as entities::Student'.parse
        s2.noErrors
        var s3 = 'var entities::Student \\as = mutable (input)'.parse
        s3.noErrors
        var s32 = 'var entities::Student s = mutable (input as entities::Student)'.parse
        s32.noErrors
        var s33 = 'var entities::Student s = (mutable input) as entities::Student'.parse
        s33.noErrors
        var s4 = 'var types::String name = (mutable input).studentName'.parse
        s4.noErrors
        var s42 = 'var types::String name = (mutable input as entities::Student).studentName'.parse
        s42.noErrors
    }

    def Statement parseStatement(CharSequence s) {
        s.parse.statements.get(0)
    }

    def JclAction parse(CharSequence s) {
        parseHelper.parse(s);
    }

    def void noErrors(EObject result) {
        val errors = result.eResource.errors
        if (!errors.empty) {
            fail('''Unexpected errors: «errors.join(", ")»''')
        }
    }

    def List<Issue> validate(EObject object) {
        val resource = object.eResource
        var validator = (resource as XtextResource).getResourceServiceProvider().getResourceValidator();
        return validator.validate(resource, CheckMode.ALL, CancelIndicator.NullImpl);
    }

}

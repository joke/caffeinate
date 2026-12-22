package io.github.joke.caffeinate.mutable

import io.github.joke.caffeinate.strategy.ClassModel
import io.github.joke.caffeinate.strategy.GenerationStrategy
import spock.lang.Specification
import spock.lang.Subject

import javax.lang.model.element.Element
import javax.annotation.processing.Filer
import javax.lang.model.element.ElementKind
import javax.lang.model.element.ElementVisitor
import javax.lang.model.element.Modifier
import javax.lang.model.element.Name
import javax.lang.model.element.PackageElement
import javax.lang.model.element.TypeElement
import javax.tools.JavaFileObject

@Subject(MutableGenerator)
class MutableGeneratorSpec extends Specification {

    GenerationStrategy analysisStrategy = Mock()
    GenerationStrategy validationStrategy = Mock()
    GenerationStrategy generationStrategy = Mock()
    Filer filer = Mock()

    final generator = new MutableGenerator(
            [analysisStrategy] as Set,
            [validationStrategy] as Set,
            [generationStrategy] as Set,
            filer
    )

    def 'runs analysis then validation then generation in order'() {
        final source = mockTypeElement('Person')
        final order = []

        when:
        generator.generate(source)

        then:
        1 * analysisStrategy.generate(source) { it instanceof ClassModel } >> { TypeElement s, ClassModel m ->
            order << 'analysis'
            m.className = 'PersonImpl'
            m.modifiers.add(Modifier.PUBLIC)
        }
        1 * validationStrategy.generate(source) { it instanceof ClassModel } >> { order << 'validation' }
        1 * generationStrategy.generate(source) { it instanceof ClassModel } >> { order << 'generation' }
        1 * filer.createSourceFile({ it instanceof CharSequence }) { it instanceof Element[] } >> mockJavaFileObject()
        0 * _

        expect:
        order == ['analysis', 'validation', 'generation']
    }

    def 'short-circuits when model has errors after validation'() {
        final source = mockTypeElement('Person')

        when:
        generator.generate(source)

        then:
        1 * analysisStrategy.generate(source) { it instanceof ClassModel } >> { TypeElement s, ClassModel m ->
            m.className = 'PersonImpl'
        }
        1 * validationStrategy.generate(source) { it instanceof ClassModel } >> { TypeElement s, ClassModel m ->
            m.hasErrors = true
        }
        0 * generationStrategy.generate(source) { it instanceof ClassModel }
        0 * filer.createSourceFile({ it instanceof CharSequence }) { it instanceof Element[] }
        0 * _
    }

    def 'short-circuits when model has errors after analysis'() {
        final source = mockTypeElement('Person')

        when:
        generator.generate(source)

        then:
        1 * analysisStrategy.generate(source) { it instanceof ClassModel } >> { TypeElement s, ClassModel m ->
            m.hasErrors = true
        }
        1 * validationStrategy.generate(source) { it instanceof ClassModel }
        0 * generationStrategy.generate(source) { it instanceof ClassModel }
        0 * filer.createSourceFile({ it instanceof CharSequence }) { it instanceof Element[] }
        0 * _
    }

    def 'writes generated file to filer'() {
        final source = mockTypeElement('Person')

        when:
        generator.generate(source)

        then:
        1 * analysisStrategy.generate(source) { it instanceof ClassModel } >> { TypeElement s, ClassModel m ->
            m.className = 'PersonImpl'
            m.modifiers.add(Modifier.PUBLIC)
        }
        1 * validationStrategy.generate(source) { it instanceof ClassModel }
        1 * generationStrategy.generate(source) { it instanceof ClassModel }
        1 * filer.createSourceFile({ it instanceof CharSequence }) { it instanceof Element[] } >> mockJavaFileObject()
        0 * _
    }

    private TypeElement mockTypeElement(String simpleName) {
        final PackageElement packageElement = Stub()
        final Name packageName = Stub()
        packageName.toString() >> 'test'
        packageElement.qualifiedName >> packageName
        packageElement.simpleName >> packageName
        packageElement.kind >> ElementKind.PACKAGE
        packageElement.enclosingElement >> null
        packageElement.accept({ it instanceof ElementVisitor }) { it == null } >> { ElementVisitor visitor, Object p -> visitor.visitPackage(packageElement, p) }

        final TypeElement element = Stub()
        final Name name = Stub()
        name.toString() >> simpleName
        element.simpleName >> name
        element.kind >> ElementKind.INTERFACE

        final Name qualifiedName = Stub()
        qualifiedName.toString() >> "test.${simpleName}"
        element.qualifiedName >> qualifiedName
        element.enclosingElement >> packageElement
        element.accept({ it instanceof ElementVisitor }) { it == null } >> { ElementVisitor visitor, Object p -> visitor.visitType(element, p) }

        element
    }

    private JavaFileObject mockJavaFileObject() {
        final JavaFileObject file = Stub()
        file.openWriter() >> new StringWriter()
        file
    }
}

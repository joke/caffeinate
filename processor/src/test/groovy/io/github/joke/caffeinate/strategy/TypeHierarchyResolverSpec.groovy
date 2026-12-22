package io.github.joke.caffeinate.strategy

import spock.lang.Specification
import spock.lang.Subject

import javax.lang.model.element.Element
import javax.lang.model.element.ElementKind
import javax.lang.model.element.ExecutableElement
import javax.lang.model.element.Modifier
import javax.lang.model.element.Name
import javax.lang.model.element.TypeElement
import javax.lang.model.type.TypeKind
import javax.lang.model.type.TypeMirror
import javax.lang.model.util.Types

class TypeHierarchyResolverSpec extends Specification {

    Types types = typesWithErasure()

    @Subject(TypeHierarchyResolver)
    final resolver = new TypeHierarchyResolver(types)

    def 'returns abstract methods from a simple type element'() {
        final method = mockAbstractMethod('getName')
        final element = mockTypeElement([], TypeKind.NONE, [method])

        when:
        final result = resolver.getAllAbstractMethods(element)

        then:
        0 * _

        expect:
        result.size() == 1
        result[0] == method
    }

    def 'returns empty list when no abstract methods'() {
        final method = mockConcreteMethod('toString')
        final element = mockTypeElement([], TypeKind.NONE, [method])

        when:
        final result = resolver.getAllAbstractMethods(element)

        then:
        0 * _

        expect:
        result.empty
    }

    def 'stops traversal when superclass type kind is NONE'() {
        final method = mockAbstractMethod('getName')
        final element = mockTypeElement([], TypeKind.NONE, [method])

        when:
        final result = resolver.getAllAbstractMethods(element)

        then:
        0 * _

        expect:
        result.size() == 1
    }

    def 'stops traversal when superclass type kind is ERROR'() {
        final method = mockAbstractMethod('getName')
        final element = mockTypeElement([], TypeKind.ERROR, [method])

        when:
        final result = resolver.getAllAbstractMethods(element)

        then:
        0 * _

        expect:
        result.size() == 1
    }

    def 'skips non-abstract superclass'() {
        final TypeElement superElement = Stub()
        final TypeMirror superSuperclass = Stub()

        final TypeMirror superMirror = Stub()

        final method = mockAbstractMethod('getName')
        final element = mockTypeElementWithSuperclass([], superMirror, [method])

        when:
        final result = resolver.getAllAbstractMethods(element)

        then:
        superElement.interfaces >> []
        superSuperclass.kind >> TypeKind.NONE
        superElement.superclass >> superSuperclass
        superElement.enclosedElements >> []
        superElement.modifiers >> EnumSet.noneOf(Modifier)
        superElement.qualifiedName >> mockName('test.Parent')
        superMirror.kind >> TypeKind.DECLARED
        types.asElement(superMirror) >> superElement
        0 * _

        expect:
        result.size() == 1
        result[0] == method
    }

    def 'skips java.lang.Object superclass'() {
        final TypeElement superElement = Stub()

        final TypeMirror superMirror = Stub()

        final method = mockAbstractMethod('getName')
        final element = mockTypeElementWithSuperclass([], superMirror, [method])

        when:
        final result = resolver.getAllAbstractMethods(element)

        then:
        superElement.qualifiedName >> mockName('java.lang.Object')
        superElement.modifiers >> EnumSet.of(Modifier.ABSTRACT)
        superMirror.kind >> TypeKind.DECLARED
        types.asElement(superMirror) >> superElement
        0 * _

        expect:
        result.size() == 1
        result[0] == method
    }

    def 'collects methods from interface hierarchy'() {
        final ifaceMethod = mockAbstractMethod('getId')
        final ifaceElement = mockTypeElement([], TypeKind.NONE, [ifaceMethod])

        final TypeMirror ifaceMirror = Stub()

        final method = mockAbstractMethod('getName')
        final element = mockTypeElement([ifaceMirror], TypeKind.NONE, [method])

        when:
        final result = resolver.getAllAbstractMethods(element)

        then:
        types.asElement(ifaceMirror) >> ifaceElement
        0 * _

        expect:
        result.size() == 2
    }

    def 'skips interface element that is not a TypeElement'() {
        final Element nonTypeElement = Stub()

        final TypeMirror ifaceMirror = Stub()

        final method = mockAbstractMethod('getName')
        final element = mockTypeElement([ifaceMirror], TypeKind.NONE, [method])

        when:
        final result = resolver.getAllAbstractMethods(element)

        then:
        types.asElement(ifaceMirror) >> nonTypeElement
        0 * _

        expect:
        result.size() == 1
        result[0] == method
    }

    def 'deduplicates methods with same key'() {
        final ifaceMethod = mockAbstractMethod('getName')
        final ifaceElement = mockTypeElement([], TypeKind.NONE, [ifaceMethod])

        final TypeMirror ifaceMirror = Stub()

        final method = mockAbstractMethod('getName')
        final element = mockTypeElement([ifaceMirror], TypeKind.NONE, [method])

        when:
        final result = resolver.getAllAbstractMethods(element)

        then:
        types.asElement(ifaceMirror) >> ifaceElement
        0 * _

        expect:
        result.size() == 1
    }

    def 'collects methods from abstract superclass hierarchy'() {
        final superMethod = mockAbstractMethod('getId')
        final superElement = mockTypeElement([], TypeKind.NONE, [superMethod])

        final TypeMirror superMirror = Stub()

        final method = mockAbstractMethod('getName')
        final element = mockTypeElementWithSuperclass([], superMirror, [method])

        when:
        final result = resolver.getAllAbstractMethods(element)

        then:
        superElement.modifiers >> EnumSet.of(Modifier.ABSTRACT)
        superElement.qualifiedName >> mockName('test.Parent')
        superMirror.kind >> TypeKind.DECLARED
        types.asElement(superMirror) >> superElement
        0 * _

        expect:
        result.size() == 2
    }

    // --- helpers ---

    private ExecutableElement mockAbstractMethod(String name) {
        final ExecutableElement method = Stub()
        final simpleName = mockName(name)
        method.simpleName >> simpleName
        method.modifiers >> EnumSet.of(Modifier.ABSTRACT, Modifier.PUBLIC)
        method.parameters >> []
        method.kind >> ElementKind.METHOD

        method
    }

    private ExecutableElement mockConcreteMethod(String name) {
        final ExecutableElement method = Stub()
        final simpleName = mockName(name)
        method.simpleName >> simpleName
        method.modifiers >> EnumSet.of(Modifier.PUBLIC)
        method.kind >> ElementKind.METHOD
        method
    }

    private TypeElement mockTypeElement(List<TypeMirror> interfaces, TypeKind superKind, List<Element> enclosed) {
        final TypeElement element = Stub()
        element.interfaces >> interfaces

        final TypeMirror superclass = Stub()
        superclass.kind >> superKind
        element.superclass >> superclass

        element.enclosedElements >> enclosed
        element.modifiers >> EnumSet.of(Modifier.ABSTRACT)
        element.qualifiedName >> mockName('test.Element')

        element
    }

    private TypeElement mockTypeElementWithSuperclass(List<TypeMirror> interfaces, TypeMirror superMirror, List<Element> enclosed) {
        final TypeElement element = Stub()
        element.interfaces >> interfaces
        element.superclass >> superMirror
        element.enclosedElements >> enclosed
        element.modifiers >> EnumSet.of(Modifier.ABSTRACT)
        element.qualifiedName >> mockName('test.Element')

        element
    }

    private Name mockName(String value) {
        final Name name = Stub()
        name.toString() >> value
        name.contentEquals { it instanceof CharSequence } >> { CharSequence s -> value == s.toString() }
        name
    }

    private Types typesWithErasure() {
        final Types types = Stub()
        types.erasure { it instanceof TypeMirror } >> { TypeMirror t ->
            final TypeMirror erased = Stub()
            erased.toString() >> "erased<${t}>"
            erased
        }
        types
    }
}

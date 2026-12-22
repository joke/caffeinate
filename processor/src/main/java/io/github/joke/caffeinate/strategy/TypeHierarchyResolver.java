package io.github.joke.caffeinate.strategy;

import static javax.lang.model.element.Modifier.ABSTRACT;
import static javax.lang.model.type.TypeKind.ERROR;
import static javax.lang.model.type.TypeKind.NONE;
import static javax.lang.model.util.ElementFilter.methodsIn;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.inject.Inject;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.TypeElement;
import javax.lang.model.util.Types;
import org.jetbrains.annotations.VisibleForTesting;

public class TypeHierarchyResolver {

    private final Types types;

    @Inject
    TypeHierarchyResolver(final Types types) {
        this.types = types;
    }

    public List<ExecutableElement> getAllAbstractMethods(final TypeElement element) {
        final var result = new ArrayList<ExecutableElement>();
        collectAbstractMethods(element, result, new HashSet<>());
        return result;
    }

    @VisibleForTesting
    void collectAbstractMethods(
            final TypeElement element, final List<ExecutableElement> result, final Set<String> seen) {
        collectFromInterfaces(element, result, seen);
        collectFromSuperclass(element, result, seen);
        collectDeclaredAbstract(element, result, seen);
    }

    @VisibleForTesting
    void collectFromInterfaces(
            final TypeElement element, final List<ExecutableElement> result, final Set<String> seen) {
        for (final var iface : element.getInterfaces()) {
            final var ifaceElement = types.asElement(iface);
            if (ifaceElement instanceof TypeElement) {
                collectAbstractMethods((TypeElement) ifaceElement, result, seen);
            }
        }
    }

    @VisibleForTesting
    void collectFromSuperclass(
            final TypeElement element, final List<ExecutableElement> result, final Set<String> seen) {
        final var superclass = element.getSuperclass();
        if (superclass.getKind() == NONE || superclass.getKind() == ERROR) {
            return;
        }
        final var superElement = (TypeElement) types.asElement(superclass);
        if (isAbstractHierarchyMember(superElement)) {
            collectAbstractMethods(superElement, result, seen);
        }
    }

    @VisibleForTesting
    boolean isAbstractHierarchyMember(final TypeElement superElement) {
        return superElement != null
                && !superElement.getQualifiedName().contentEquals("java.lang.Object")
                && superElement.getModifiers().contains(ABSTRACT);
    }

    @VisibleForTesting
    void collectDeclaredAbstract(
            final TypeElement element, final List<ExecutableElement> result, final Set<String> seen) {
        for (final var method : methodsIn(element.getEnclosedElements())) {
            if (method.getModifiers().contains(ABSTRACT) && seen.add(methodKey(method))) {
                result.add(method);
            }
        }
    }

    @VisibleForTesting
    String methodKey(final ExecutableElement method) {
        final var key = new StringBuilder(method.getSimpleName().toString()).append("::");
        method.getParameters()
                .forEach(p -> key.append(types.erasure(p.asType())).append(','));
        return key.toString();
    }
}

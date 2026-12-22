package io.github.joke.caffeinate.mutable;

import static io.github.joke.caffeinate.strategy.PropertyUtils.extractProperty;
import static io.github.joke.caffeinate.strategy.PropertyUtils.isGetterMethod;
import static io.github.joke.caffeinate.strategy.PropertyUtils.isSetterMethod;
import static javax.lang.model.type.TypeKind.VOID;
import static javax.tools.Diagnostic.Kind.ERROR;

import io.github.joke.caffeinate.strategy.ClassModel;
import io.github.joke.caffeinate.strategy.GenerationStrategy;
import io.github.joke.caffeinate.strategy.TypeHierarchyResolver;
import javax.annotation.processing.Messager;
import javax.inject.Inject;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.TypeElement;
import org.jetbrains.annotations.VisibleForTesting;

public class MutablePropertyDiscoveryStrategy implements GenerationStrategy {

    private final Messager messager;
    private final TypeHierarchyResolver resolver;

    @Inject
    MutablePropertyDiscoveryStrategy(final Messager messager, final TypeHierarchyResolver resolver) {
        this.messager = messager;
        this.resolver = resolver;
    }

    @Override
    public void generate(final TypeElement source, final ClassModel model) {
        resolver.getAllAbstractMethods(source).forEach(method -> classify(method, model));
    }

    @VisibleForTesting
    void classify(final ExecutableElement method, final ClassModel model) {
        if (isGetterMethod(method)) {
            model.getProperties().add(extractProperty(method));
        } else if (isSetterMethod(method)) {
            model.getDeclaredSetters().add(method);
        } else {
            reportError(method, model);
        }
    }

    @VisibleForTesting
    void reportError(final ExecutableElement method, final ClassModel model) {
        messager.printMessage(ERROR, errorMessage(method), method);
        model.setHasErrors(true);
    }

    @VisibleForTesting
    String errorMessage(final ExecutableElement method) {
        if (!method.getParameters().isEmpty()) {
            return "Methods in @Mutable interfaces must have no parameters (except setters)";
        }
        if (method.getReturnType().getKind() == VOID) {
            return "Void methods in @Mutable interfaces must follow set* naming convention";
        }
        return "Methods in @Mutable interfaces must follow get*/is*/set* naming convention";
    }
}

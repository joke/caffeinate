package io.github.joke.caffeinate.strategy;

import static io.github.joke.caffeinate.strategy.PropertyUtils.extractProperty;
import static io.github.joke.caffeinate.strategy.PropertyUtils.isGetterMethod;
import static javax.lang.model.type.TypeKind.VOID;
import static javax.tools.Diagnostic.Kind.ERROR;

import javax.annotation.processing.Messager;
import javax.inject.Inject;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.TypeElement;
import org.jetbrains.annotations.VisibleForTesting;

public class PropertyDiscoveryStrategy implements GenerationStrategy {

    private final Messager messager;
    private final TypeHierarchyResolver resolver;

    @Inject
    PropertyDiscoveryStrategy(final Messager messager, final TypeHierarchyResolver resolver) {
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
            return "Methods in @Immutable interfaces must have no parameters";
        }
        if (method.getReturnType().getKind() == VOID) {
            return "Methods in @Immutable interfaces must not return void";
        }
        return "Methods in @Immutable interfaces must follow get*/is* naming convention";
    }
}

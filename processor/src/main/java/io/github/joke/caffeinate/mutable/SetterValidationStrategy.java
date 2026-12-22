package io.github.joke.caffeinate.mutable;

import static java.lang.Character.toLowerCase;
import static javax.tools.Diagnostic.Kind.ERROR;

import com.palantir.javapoet.TypeName;
import io.github.joke.caffeinate.strategy.ClassModel;
import io.github.joke.caffeinate.strategy.GenerationStrategy;
import javax.annotation.processing.Messager;
import javax.inject.Inject;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.TypeElement;
import org.jetbrains.annotations.VisibleForTesting;

public class SetterValidationStrategy implements GenerationStrategy {

    private final Messager messager;

    @Inject
    SetterValidationStrategy(final Messager messager) {
        this.messager = messager;
    }

    @Override
    public void generate(final TypeElement source, final ClassModel model) {
        model.getDeclaredSetters().forEach(setter -> validate(setter, model));
    }

    @VisibleForTesting
    void validate(final ExecutableElement setter, final ClassModel model) {
        final var setterName = setter.getSimpleName().toString();
        final var expectedField = toLowerCase(setterName.charAt(3)) + setterName.substring(4);
        final var paramType = TypeName.get(setter.getParameters().get(0).asType());

        final var matched = model.getProperties().stream()
                .anyMatch(property -> property.getFieldName().equals(expectedField)
                        && property.getType().equals(paramType));
        if (!matched) {
            messager.printMessage(
                    ERROR, "Setter " + setterName + " does not match any getter-derived property", setter);
            model.setHasErrors(true);
        }
    }
}

package io.github.joke.caffeinate.strategy;

import static io.github.joke.caffeinate.strategy.ConstructorSupport.addAssignedParameter;
import static io.github.joke.caffeinate.strategy.ConstructorSupport.publicConstructor;

import javax.inject.Inject;
import javax.lang.model.element.TypeElement;

public class ConstructorStrategy implements GenerationStrategy {

    @Inject
    ConstructorStrategy() {}

    @Override
    public void generate(final TypeElement source, final ClassModel model) {
        if (model.getProperties().isEmpty()) {
            return;
        }

        final var constructor = publicConstructor(source);
        model.getProperties().forEach(property -> addAssignedParameter(constructor, property));
        model.getMethods().add(constructor.build());
    }
}

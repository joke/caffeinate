package io.github.joke.caffeinate.mutable;

import static io.github.joke.caffeinate.strategy.ConstructorSupport.addAssignedParameter;
import static io.github.joke.caffeinate.strategy.ConstructorSupport.publicConstructor;

import io.github.joke.caffeinate.strategy.ClassModel;
import io.github.joke.caffeinate.strategy.GenerationStrategy;
import javax.inject.Inject;
import javax.lang.model.element.TypeElement;

public class MutableConstructorStrategy implements GenerationStrategy {

    @Inject
    MutableConstructorStrategy() {}

    @Override
    public void generate(final TypeElement source, final ClassModel model) {
        model.getMethods().add(publicConstructor(source).build());

        if (!model.getProperties().isEmpty()) {
            final var allArgs = publicConstructor(source);
            model.getProperties().forEach(property -> addAssignedParameter(allArgs, property));
            model.getMethods().add(allArgs.build());
        }
    }
}

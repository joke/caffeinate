package io.github.joke.caffeinate.mutable;

import static javax.lang.model.element.Modifier.PRIVATE;

import com.palantir.javapoet.FieldSpec;
import io.github.joke.caffeinate.strategy.ClassModel;
import io.github.joke.caffeinate.strategy.GenerationStrategy;
import javax.inject.Inject;
import javax.lang.model.element.TypeElement;

public class MutableFieldStrategy implements GenerationStrategy {

    @Inject
    MutableFieldStrategy() {}

    @Override
    public void generate(TypeElement source, final ClassModel model) {
        for (final var property : model.getProperties()) {
            final var field = FieldSpec.builder(property.getType(), property.getFieldName(), PRIVATE);
            property.getAnnotations().forEach(field::addAnnotation);
            model.getFields().add(field.build());
        }
    }
}

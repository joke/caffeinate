package io.github.joke.caffeinate.strategy;

import static javax.lang.model.element.Modifier.FINAL;
import static javax.lang.model.element.Modifier.PRIVATE;

import com.palantir.javapoet.FieldSpec;
import javax.inject.Inject;
import javax.lang.model.element.TypeElement;

public class FieldStrategy implements GenerationStrategy {

    @Inject
    FieldStrategy() {}

    @Override
    public void generate(TypeElement source, final ClassModel model) {
        for (final var property : model.getProperties()) {
            final var field = FieldSpec.builder(property.getType(), property.getFieldName(), PRIVATE, FINAL);
            property.getAnnotations().forEach(field::addAnnotation);
            model.getFields().add(field.build());
        }
    }
}

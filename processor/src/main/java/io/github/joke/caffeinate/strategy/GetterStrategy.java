package io.github.joke.caffeinate.strategy;

import static com.palantir.javapoet.MethodSpec.methodBuilder;
import static javax.lang.model.element.Modifier.PUBLIC;

import javax.inject.Inject;
import javax.lang.model.element.TypeElement;

public class GetterStrategy implements GenerationStrategy {

    @Inject
    GetterStrategy() {}

    @Override
    public void generate(TypeElement source, final ClassModel model) {
        for (final var property : model.getProperties()) {
            final var getter = methodBuilder(property.getGetterName())
                    .addAnnotation(Override.class)
                    .addModifiers(PUBLIC)
                    .returns(property.getType())
                    .addStatement("return this.$N", property.getFieldName());
            property.getAnnotations().forEach(getter::addAnnotation);
            model.getMethods().add(getter.build());
        }
    }
}

package io.github.joke.caffeinate.mutable;

import static com.palantir.javapoet.MethodSpec.methodBuilder;
import static io.github.joke.caffeinate.strategy.PropertyUtils.setterNameForField;
import static javax.lang.model.element.Modifier.PUBLIC;

import com.palantir.javapoet.ParameterSpec;
import io.github.joke.caffeinate.strategy.ClassModel;
import io.github.joke.caffeinate.strategy.GenerationStrategy;
import javax.inject.Inject;
import javax.lang.model.element.TypeElement;

public class SetterStrategy implements GenerationStrategy {

    @Inject
    SetterStrategy() {}

    @Override
    public void generate(TypeElement source, final ClassModel model) {
        for (final var property : model.getProperties()) {
            final var param = ParameterSpec.builder(property.getType(), property.getFieldName());
            property.getAnnotations().forEach(param::addAnnotation);
            final var setter = methodBuilder(setterNameForField(property.getFieldName()))
                    .addModifiers(PUBLIC)
                    .returns(void.class)
                    .addParameter(param.build())
                    .addStatement("this.$N = $N", property.getFieldName(), property.getFieldName())
                    .build();
            model.getMethods().add(setter);
        }
    }
}

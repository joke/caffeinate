package io.github.joke.caffeinate.strategy;

import static javax.lang.model.element.ElementKind.INTERFACE;
import static javax.lang.model.element.Modifier.PUBLIC;

import com.palantir.javapoet.ClassName;
import javax.inject.Inject;
import javax.lang.model.element.TypeElement;

public class ClassStructureStrategy implements GenerationStrategy {

    @Inject
    ClassStructureStrategy() {}

    @Override
    public void generate(final TypeElement source, final ClassModel model) {
        model.setClassName(source.getSimpleName() + "Impl");
        model.getModifiers().add(PUBLIC);
        if (source.getKind() == INTERFACE) {
            model.getSuperinterfaces().add(ClassName.get(source));
        } else {
            model.setSuperclass(ClassName.get(source));
        }
    }
}

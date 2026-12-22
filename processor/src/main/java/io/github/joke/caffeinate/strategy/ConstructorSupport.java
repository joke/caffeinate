package io.github.joke.caffeinate.strategy;

import static com.palantir.javapoet.MethodSpec.constructorBuilder;
import static javax.lang.model.element.ElementKind.INTERFACE;
import static javax.lang.model.element.Modifier.PUBLIC;

import com.palantir.javapoet.MethodSpec;
import com.palantir.javapoet.ParameterSpec;
import javax.lang.model.element.TypeElement;

public final class ConstructorSupport {

    private ConstructorSupport() {}

    /** Starts a public constructor that calls super(), unless the source is an interface. */
    public static MethodSpec.Builder publicConstructor(final TypeElement source) {
        final var constructor = constructorBuilder().addModifiers(PUBLIC);
        if (source.getKind() != INTERFACE) {
            constructor.addStatement("super()");
        }
        return constructor;
    }

    /** Adds a parameter for the property and assigns it to the field of the same name. */
    public static void addAssignedParameter(final MethodSpec.Builder constructor, final Property property) {
        final var param = ParameterSpec.builder(property.getType(), property.getFieldName());
        property.getAnnotations().forEach(param::addAnnotation);
        constructor.addParameter(param.build());
        constructor.addStatement("this.$N = $N", property.getFieldName(), property.getFieldName());
    }
}

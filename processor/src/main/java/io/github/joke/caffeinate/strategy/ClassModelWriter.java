package io.github.joke.caffeinate.strategy;

import static com.palantir.javapoet.TypeSpec.classBuilder;

import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.JavaFile;
import com.palantir.javapoet.TypeSpec;
import java.io.IOException;
import javax.annotation.processing.Filer;
import javax.lang.model.element.TypeElement;

public final class ClassModelWriter {

    private ClassModelWriter() {}

    public static void write(final ClassModel model, final TypeElement source, final Filer filer) throws IOException {
        JavaFile.builder(ClassName.get(source).packageName(), toTypeSpec(model))
                .build()
                .writeTo(filer);
    }

    public static TypeSpec toTypeSpec(final ClassModel model) {
        final var builder = classBuilder(model.getClassName());
        model.getModifiers().forEach(builder::addModifiers);
        model.getSuperinterfaces().forEach(builder::addSuperinterface);
        if (model.getSuperclass() != null) {
            builder.superclass(model.getSuperclass());
        }
        model.getFields().forEach(builder::addField);
        model.getMethods().forEach(builder::addMethod);
        return builder.build();
    }
}

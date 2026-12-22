package io.github.joke.caffeinate.strategy;

import static java.lang.Character.toLowerCase;
import static java.lang.Character.toUpperCase;
import static java.util.stream.Collectors.toList;
import static javax.lang.model.type.TypeKind.VOID;

import com.palantir.javapoet.AnnotationSpec;
import com.palantir.javapoet.TypeName;
import javax.lang.model.element.ExecutableElement;
import org.jetbrains.annotations.VisibleForTesting;

public final class PropertyUtils {

    private PropertyUtils() {}

    public static boolean isGetterMethod(final ExecutableElement method) {
        return method.getParameters().isEmpty()
                && method.getReturnType().getKind() != VOID
                && hasGetterName(method.getSimpleName().toString());
    }

    @VisibleForTesting
    static boolean hasGetterName(final String name) {
        return startsWithAndLonger(name, "get", 3) || startsWithAndLonger(name, "is", 2);
    }

    @VisibleForTesting
    static boolean startsWithAndLonger(final String name, final String prefix, final int minLength) {
        return name.startsWith(prefix) && name.length() > minLength;
    }

    public static boolean isSetterMethod(final ExecutableElement method) {
        final var name = method.getSimpleName().toString();
        return method.getParameters().size() == 1
                && method.getReturnType().getKind() == VOID
                && name.startsWith("set")
                && name.length() > 3;
    }

    public static Property extractProperty(final ExecutableElement method) {
        final var methodName = method.getSimpleName().toString();
        final var fieldName = fieldNameOf(methodName);

        final var type = TypeName.get(method.getReturnType());

        final var annotations = method.getAnnotationMirrors().stream()
                .filter(m -> m.getAnnotationType().asElement().getSimpleName().contentEquals("Nullable"))
                .map(AnnotationSpec::get)
                .collect(toList());

        return new Property(fieldName, type, methodName, annotations);
    }

    @VisibleForTesting
    static String fieldNameOf(final String methodName) {
        if (startsWithAndLonger(methodName, "get", 3)) {
            return decapitalize(methodName.substring(3));
        }
        if (startsWithAndLonger(methodName, "is", 2)) {
            return decapitalize(methodName.substring(2));
        }
        throw new IllegalArgumentException("Not a getter method: " + methodName);
    }

    @VisibleForTesting
    static String decapitalize(final String name) {
        return toLowerCase(name.charAt(0)) + name.substring(1);
    }

    public static String setterNameForField(final String fieldName) {
        return "set" + toUpperCase(fieldName.charAt(0)) + fieldName.substring(1);
    }
}

package io.github.joke.caffeinate.strategy;

import com.palantir.javapoet.FieldSpec;
import com.palantir.javapoet.MethodSpec;
import com.palantir.javapoet.TypeName;
import java.util.ArrayList;
import java.util.List;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.Modifier;
import org.jspecify.annotations.Nullable;

// A mutable model that the strategies fill in, so it holds state and has no behaviour of its own by design.
@SuppressWarnings("PMD.DataClass")
public class ClassModel {

    private String className = "";
    private boolean errorsDetected;
    private final List<Modifier> modifiers = new ArrayList<>();
    private final List<TypeName> superinterfaces = new ArrayList<>();
    private @Nullable TypeName superclass;
    private final List<Property> properties = new ArrayList<>();
    private final List<FieldSpec> fields = new ArrayList<>();
    private final List<MethodSpec> methods = new ArrayList<>();
    private final List<ExecutableElement> declaredSetters = new ArrayList<>();

    public String getClassName() {
        return className;
    }

    public void setClassName(final String className) {
        this.className = className;
    }

    public boolean hasErrors() {
        return errorsDetected;
    }

    public void setHasErrors(final boolean hasErrors) {
        this.errorsDetected = hasErrors;
    }

    public List<Modifier> getModifiers() {
        return modifiers;
    }

    public List<TypeName> getSuperinterfaces() {
        return superinterfaces;
    }

    public @Nullable TypeName getSuperclass() {
        return superclass;
    }

    public void setSuperclass(final TypeName superclass) {
        this.superclass = superclass;
    }

    public List<Property> getProperties() {
        return properties;
    }

    public List<FieldSpec> getFields() {
        return fields;
    }

    public List<MethodSpec> getMethods() {
        return methods;
    }

    public List<ExecutableElement> getDeclaredSetters() {
        return declaredSetters;
    }
}

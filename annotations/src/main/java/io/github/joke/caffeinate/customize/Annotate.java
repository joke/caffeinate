package io.github.joke.caffeinate.customize;

import static io.github.joke.caffeinate.customize.Annotate.Target.AUTO;
import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.SOURCE;

import java.lang.annotation.Annotation;
import java.lang.annotation.Documented;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;

// The fully qualified Target avoids a clash with the nested Target enum below, so the import rule is suppressed.
@SuppressWarnings("PMD.UseTypeImports")
@Documented
@Retention(SOURCE)
@java.lang.annotation.Target({TYPE, METHOD})
@Repeatable(Annotate.Annotates.class)
public @interface Annotate {

    Class<? extends Annotation> value();

    String argument() default "";

    Target[] targets() default {AUTO};

    enum Target {
        AUTO,
        CONSTRUCTOR,
        FIELD,
        GETTER,
        SETTER
    }

    @Documented
    @Retention(SOURCE)
    @java.lang.annotation.Target({TYPE, METHOD})
    @interface Annotates {
        Annotate[] value() default {};
    }
}

package io.github.joke.caffeinate;

import static javax.lang.model.SourceVersion.latestSupported;
import static javax.lang.model.element.ElementKind.CLASS;
import static javax.lang.model.element.ElementKind.INTERFACE;
import static javax.lang.model.element.Modifier.ABSTRACT;
import static javax.lang.model.util.ElementFilter.constructorsIn;
import static javax.tools.Diagnostic.Kind.ERROR;

import com.google.auto.service.AutoService;
import io.github.joke.caffeinate.component.DaggerProcessorComponent;
import io.github.joke.caffeinate.component.ProcessorModule;
import io.github.joke.caffeinate.immutable.ImmutableSubcomponent;
import io.github.joke.caffeinate.mutable.MutableSubcomponent;
import java.io.IOException;
import java.util.Optional;
import java.util.Set;
import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.ProcessingEnvironment;
import javax.annotation.processing.Processor;
import javax.annotation.processing.RoundEnvironment;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Element;
import javax.lang.model.element.TypeElement;
import org.jetbrains.annotations.VisibleForTesting;

@AutoService(Processor.class)
public class CaffeinateProcessor extends AbstractProcessor {

    private ImmutableSubcomponent immutableSubcomponent;
    private MutableSubcomponent mutableSubcomponent;

    // AbstractProcessor.init is declared synchronized, and ErrorProne requires an override to match it. A block lock
    // would not satisfy that check, so the method-level lock stays.
    @Override
    @SuppressWarnings("PMD.AvoidSynchronizedAtMethodLevel")
    public synchronized void init(final ProcessingEnvironment processingEnv) {
        super.init(processingEnv);
        final var component = DaggerProcessorComponent.builder()
                .processorModule(new ProcessorModule(processingEnv))
                .build();
        immutableSubcomponent = component.immutable().create();
        mutableSubcomponent = component.mutable().create();
    }

    @Override
    public Set<String> getSupportedAnnotationTypes() {
        return Set.of(Immutable.class.getCanonicalName(), Mutable.class.getCanonicalName());
    }

    @Override
    public SourceVersion getSupportedSourceVersion() {
        return latestSupported();
    }

    @Override
    public boolean process(final Set<? extends TypeElement> annotations, final RoundEnvironment roundEnv) {
        for (final var annotation : annotations) {
            for (final var element : roundEnv.getElementsAnnotatedWith(annotation)) {
                processElement(annotation, element);
            }
        }
        return false;
    }

    @VisibleForTesting
    void processElement(final TypeElement annotation, final Element element) {
        final var problem = problemWith(annotation, element);
        if (problem.isPresent()) {
            error(element, problem.get());
        } else {
            generate(annotation.getQualifiedName().toString(), (TypeElement) element);
        }
    }

    @VisibleForTesting
    Optional<String> problemWith(final TypeElement annotation, final Element element) {
        final var name = "@" + annotation.getSimpleName();
        if (isInterfaceOrAbstractClass(element)) {
            return noArgsProblem(name, element);
        }
        return Optional.of(name + " can only be applied to interfaces or abstract classes");
    }

    @VisibleForTesting
    Optional<String> noArgsProblem(final String name, final Element element) {
        return lacksNoArgsConstructor(element)
                ? Optional.of(name + " on abstract classes requires a no-args constructor")
                : Optional.empty();
    }

    @VisibleForTesting
    boolean isInterfaceOrAbstractClass(final Element element) {
        return isInterface(element) || isAbstractClass(element);
    }

    @VisibleForTesting
    boolean lacksNoArgsConstructor(final Element element) {
        return isAbstractClass(element) && !hasNoArgsConstructor((TypeElement) element);
    }

    @VisibleForTesting
    boolean isInterface(final Element element) {
        return element.getKind() == INTERFACE;
    }

    @VisibleForTesting
    boolean isAbstractClass(final Element element) {
        return element.getKind() == CLASS && element.getModifiers().contains(ABSTRACT);
    }

    @VisibleForTesting
    void generate(final String annotationName, final TypeElement element) {
        try {
            if (annotationName.equals(Immutable.class.getCanonicalName())) {
                immutableSubcomponent.generator().generate(element);
            } else if (annotationName.equals(Mutable.class.getCanonicalName())) {
                mutableSubcomponent.generator().generate(element);
            }
        } catch (IOException e) {
            error(element, "Failed to generate implementation: " + e.getMessage());
        }
    }

    @VisibleForTesting
    void error(final Element element, final String message) {
        processingEnv.getMessager().printMessage(ERROR, message, element);
    }

    @VisibleForTesting
    boolean hasNoArgsConstructor(final TypeElement element) {
        final var constructors = constructorsIn(element.getEnclosedElements());
        return constructors.isEmpty()
                || constructors.stream().anyMatch(c -> c.getParameters().isEmpty());
    }
}

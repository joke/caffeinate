package io.github.joke.caffeinate.mutable;

import static io.github.joke.caffeinate.strategy.ClassModelWriter.write;

import io.github.joke.caffeinate.phase.AnalysisPhase;
import io.github.joke.caffeinate.phase.GenerationPhase;
import io.github.joke.caffeinate.phase.ValidationPhase;
import io.github.joke.caffeinate.strategy.ClassModel;
import io.github.joke.caffeinate.strategy.GenerationStrategy;
import java.io.IOException;
import java.util.Set;
import javax.annotation.processing.Filer;
import javax.inject.Inject;
import javax.lang.model.element.TypeElement;
import org.jetbrains.annotations.VisibleForTesting;

public class MutableGenerator {

    private final Set<GenerationStrategy> analysisStrategies;
    private final Set<GenerationStrategy> validationStrategies;
    private final Set<GenerationStrategy> generationStrategies;
    private final Filer filer;

    @Inject
    MutableGenerator(
            @AnalysisPhase final Set<GenerationStrategy> analysisStrategies,
            @ValidationPhase final Set<GenerationStrategy> validationStrategies,
            @GenerationPhase final Set<GenerationStrategy> generationStrategies,
            final Filer filer) {
        this.analysisStrategies = analysisStrategies;
        this.validationStrategies = validationStrategies;
        this.generationStrategies = generationStrategies;
        this.filer = filer;
    }

    public void generate(final TypeElement source) throws IOException {
        final var model = new ClassModel();
        runAll(analysisStrategies, source, model);
        runAll(validationStrategies, source, model);
        if (model.hasErrors()) {
            return;
        }
        runAll(generationStrategies, source, model);
        write(model, source, filer);
    }

    @VisibleForTesting
    void runAll(final Set<GenerationStrategy> strategies, final TypeElement source, final ClassModel model) {
        strategies.forEach(strategy -> strategy.generate(source, model));
    }
}

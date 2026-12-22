package net.ihe.gazelle.maestro.assertion.step.technical.factory;

import net.ihe.gazelle.maestro.api.business.test.Step;
import net.ihe.gazelle.maestro.assertion.step.business.prefix.AssertStartsWithStepDefinition;
import net.ihe.gazelle.maestro.assertion.step.business.prefix.AssertStartsWithStepExecutor;
import net.ihe.gazelle.maestro.spi.business.Handler;
import net.ihe.gazelle.maestro.spi.business.StepDefinition;
import net.ihe.gazelle.maestro.spi.business.StepExecutor;
import net.ihe.gazelle.maestro.spi.technical.StepExecutorFactory;

import java.util.Map;
import java.util.Optional;

public final class AssertStartsWithStepExecutorFactory implements StepExecutorFactory {
    @Override
    public String getSupportedStep() {
        return AssertStartsWithStepDefinition.TYPE;
    }

    @Override
    public Optional<StepDefinition> getStepDefinition() {
        return Optional.of(new AssertStartsWithStepDefinition());
    }

    @Override
    public Map<String, Class<? extends Handler>> getRequiredServices(Step step) {
        return Map.of();
    }

    @Override
    public StepExecutor createStepExecutor(Step step, Map<String, Handler> handlers) {
        return new AssertStartsWithStepExecutor();
    }
}

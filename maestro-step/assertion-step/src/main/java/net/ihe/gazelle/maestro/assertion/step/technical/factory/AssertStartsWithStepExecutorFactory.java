package net.ihe.gazelle.maestro.assertion.step.technical.factory;

import net.ihe.gazelle.maestro.api.business.test.Step;
import net.ihe.gazelle.maestro.assertion.step.business.prefix.AssertStartsWithStepExecutor;
import net.ihe.gazelle.maestro.spi.business.Handler;
import net.ihe.gazelle.maestro.spi.business.StepExecutor;
import net.ihe.gazelle.maestro.spi.technical.StepExecutorFactory;

import java.util.Map;

/** Creates the executor for a case-sensitive prefix assertion. */
public final class AssertStartsWithStepExecutorFactory implements StepExecutorFactory {
    /** Provides the public no-argument constructor used by the service loader. */
    public AssertStartsWithStepExecutorFactory() { /* No dependencies. */ }

    @Override
    public String getSupportedStep() {
        return "ASSERT_STARTS_WITH";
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

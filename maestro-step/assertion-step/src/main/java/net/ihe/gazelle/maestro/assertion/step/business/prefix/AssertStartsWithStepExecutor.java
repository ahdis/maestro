package net.ihe.gazelle.maestro.assertion.step.business.prefix;

import net.ihe.gazelle.maestro.api.business.property.StringProperty;
import net.ihe.gazelle.maestro.api.business.testreport.StepResult;
import net.ihe.gazelle.maestro.api.business.testreport.StepRunReport;
import net.ihe.gazelle.maestro.api.business.testreport.StepRunReportBuilder;
import net.ihe.gazelle.maestro.spi.business.StepExecutor;
import net.ihe.gazelle.maestro.spi.business.StepRun;

import java.util.List;

/** Checks a case-sensitive prefix without exposing the tested value in failure reports. */
public final class AssertStartsWithStepExecutor implements StepExecutor {
    /** Creates a stateless executor that can be reused across step runs. */
    public AssertStartsWithStepExecutor() { /* No dependencies. */ }

    @Override
    public StepRunReport execute(StepRun stepRun) {
        String prefix = stepRun.getPropertyValue(AssertStartsWithStepDefinition.PREFIX);
        String actual = stepRun.getPropertyValue(AssertStartsWithStepDefinition.ACTUAL);
        StepRunReportBuilder report = new StepRunReportBuilder()
                .setStepName(stepRun.getName()).setType(stepRun.getType());
        if (prefix != null && !prefix.isBlank() && actual != null && actual.startsWith(prefix)) {
            return report.setResult(StepResult.PASSED).build();
        }
        // Do not copy the tested value into the report: it may be a patient identifier.
        return report.setResult(StepResult.FAILED).setOutputs(List.of(new StringProperty(
                AssertStartsWithStepDefinition.FAILURE_MESSAGE, "The value must start with the expected non-empty prefix."))).build();
    }
}

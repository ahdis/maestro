/*
 * Copyright 2026 IHE International.
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package net.ihe.gazelle.maestro.interpreter.business.steps;

import net.ihe.gazelle.lang.ExecutionRuntimeException;
import net.ihe.gazelle.lang.InterruptedRuntimeException;
import net.ihe.gazelle.lang.TimeoutRuntimeException;
import net.ihe.gazelle.maestro.api.business.message.GradingCompleted;
import net.ihe.gazelle.maestro.api.business.testreport.StepRunReport;
import net.ihe.gazelle.maestro.interpreter.business.MaestroSession;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class Grading extends Step {

    public static final String TYPE = "GRADING";

    private List<String> criteria = new ArrayList<>();

    @Override
    public StepRunReport execute(MaestroSession session) {
        session.onStepRunStarted(name + " " + TYPE);
        CompletableFuture<GradingCompleted> future = session.askGrading(description);

        try {
            GradingCompleted gradingCompleted = future.get(100000, TimeUnit.MILLISECONDS);

            session.onStepRunFinished(name + " " + TYPE);
            return new StepRunReport()
                    .setStepName(name)
                    .setType(TYPE)
                    .setResult(gradingCompleted.getResult().toStepResult());
        } catch (TimeoutException e) {
            throw new TimeoutRuntimeException("Timeout while waiting for user", e);
        } catch (ExecutionException e) {
            throw new ExecutionRuntimeException(e);
        } catch (InterruptedException _) {
            Thread.currentThread().interrupt();
            throw new InterruptedRuntimeException("Interrupted while waiting for user");
        }
    }

    public List<String> getCriteria() {
        return criteria;
    }

    public Grading setCriteria(List<String> criteria) {
        this.criteria = criteria;
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Grading grading)) return false;
        if (!super.equals(o)) return false;
        return Objects.equals(criteria, grading.criteria);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), criteria);
    }
}

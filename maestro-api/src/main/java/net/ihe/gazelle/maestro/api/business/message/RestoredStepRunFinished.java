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

package net.ihe.gazelle.maestro.api.business.message;

import net.ihe.gazelle.lang.Event;

import java.io.Serial;
import java.util.ArrayList;
import java.util.List;

/**
 * Message sent when a test run is restored to push untracked step runs.
 */
@Event
public class RestoredStepRunFinished implements Message {

    @Serial
    private static final long serialVersionUID = -3299698906365166393L;

    /**
     * The session id of the execution
     */
    private String sessionId;

    /**
     * The finished step run messages restored for this test run.
     */
    private final List<StepRunFinished> stepRunsFinished;

    /**
     * Default constructor.
     */
    public RestoredStepRunFinished() {
        stepRunsFinished = new ArrayList<>();
    }

    /**
     * Retrieves the session id of the execution.
     *
     * @return the session id
     */
    public String getSessionId() {
        return sessionId;
    }

    /**
     * Sets the session id of the execution.
     *
     * @param sessionId the session id
     * @return this restored step run finished message
     */
    public RestoredStepRunFinished setSessionId(String sessionId) {
        this.sessionId = sessionId;
        return this;
    }

    /**
     * Retrieves the finished step run messages restored for this test run.
     *
     * @return a new list containing the finished step run messages
     */
    public List<StepRunFinished> getStepRunsFinished() {
        return new ArrayList<>(stepRunsFinished);
    }

    /**
     * Adds a finished step run message to this restored step run finished message.
     *
     * @param stepRunFinished the finished step run message to add
     * @return this restored step run finished message
     */
    public RestoredStepRunFinished addStepRunFinished(StepRunFinished stepRunFinished) {
        stepRunsFinished.add(stepRunFinished);
        return this;
    }
}

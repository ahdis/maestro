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

import net.ihe.gazelle.maestro.interpreter.business.MaestroSession;

import java.util.Objects;

public class ITB extends Step {

    public static final String TYPE = "ITB";

    private String testCase;
    private String systemID;
    private String actorID;
    private String executionMode;

    @Override
    public Object execute(MaestroSession session) {
        return null;
    }

    public String getTestCase() {
        return testCase;
    }

    public ITB setTestCase(String testCase) {
        this.testCase = testCase;
        return this;
    }

    public String getSystemID() {
        return systemID;
    }

    public ITB setSystemID(String systemID) {
        this.systemID = systemID;
        return this;
    }

    public String getActorID() {
        return actorID;
    }

    public ITB setActorID(String actorID) {
        this.actorID = actorID;
        return this;
    }

    public String getExecutionMode() {
        return executionMode;
    }

    public ITB setExecutionMode(String executionMode) {
        this.executionMode = executionMode;
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof ITB itb)) return false;
        if (!super.equals(o)) return false;
        return Objects.equals(testCase, itb.testCase)
                && Objects.equals(systemID, itb.systemID)
                && Objects.equals(actorID, itb.actorID)
                && Objects.equals(executionMode, itb.executionMode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), testCase, systemID, actorID, executionMode);
    }
}

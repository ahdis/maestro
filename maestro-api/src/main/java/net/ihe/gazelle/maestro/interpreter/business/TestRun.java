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

package net.ihe.gazelle.maestro.interpreter.business;

import net.ihe.gazelle.maestro.api.business.property.Property;
import net.ihe.gazelle.maestro.interpreter.business.structure.Test;

import java.util.ArrayList;
import java.util.List;

public class TestRun {

    private List<Property> inputs = new ArrayList<>();
    private Test test;

    public TestRun() {
        // Default constructor
    }

    public TestRun(Test test) {
        this.test = test;
    }

    public List<Property> getInputs() {
        return inputs;
    }

    public TestRun setInputs(List<Property> inputs) {
        this.inputs = inputs;
        return this;
    }

    public Test getTest() {
        return test;
    }

    public TestRun setTest(Test test) {
        this.test = test;
        return this;
    }
}

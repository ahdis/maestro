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

package net.ihe.gazelle.maestro.transaction.step.business;

import net.ihe.gazelle.maestro.api.business.property.Property;
import net.ihe.gazelle.maestro.api.business.test.SupportedBooleanInput;
import net.ihe.gazelle.maestro.api.business.test.SupportedInput;
import net.ihe.gazelle.maestro.api.business.test.SupportedTextInput;
import net.ihe.gazelle.maestro.spi.business.StepDefinition;

import java.io.Serial;
import java.util.List;
import java.util.Map;

public class TransactionStepDefinition implements StepDefinition {

    @Serial
    private static final long serialVersionUID = 6394401485732075091L;

    /**
     * The type identifier for the transaction step.
     */
    public static final String TYPE = "TRANSACTION";

    public static final String FROM = "from";

    public static final String TO = "to";

    public static final String TRANSACTION_ID = "transactionId";

    public static final String OPERATION_ID = "operationId";

    public static final String REQUEST = "request";

    public static final String RESPONSE = "response";

    public static final String TRANSACTION_INPUTS = "transactionInputs";

    public static final String IS_SECURED = "isSecured";


    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public List<SupportedInput> getSupportedInputs() {
        return List.of(
                new SupportedTextInput().setId(FROM).setLabel("From").setRequired(true),
                new SupportedTextInput().setId(TO).setLabel("To").setRequired(true),
                new SupportedTextInput().setId(TRANSACTION_ID).setLabel("Transaction ID").setRequired(true),
                new SupportedTextInput().setId(OPERATION_ID).setLabel("Operation ID").setRequired(false),
                new SupportedTextInput().setId(REQUEST).setLabel("Request").setRequired(true),
                new SupportedTextInput().setId(RESPONSE).setLabel("Response").setRequired(false),
                new SupportedTextInput().setId(TRANSACTION_INPUTS).setLabel("Transaction Inputs").setRequired(false),
                new SupportedBooleanInput().setId(IS_SECURED).setLabel("Is Secured").setRequired(true)
        );
    }

    @Override
    public Map<String, Class<? extends Property>> getOutputsDefinition() {
        return Map.of();
    }
}

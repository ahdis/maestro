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

package net.ihe.gazelle.maestro.api.technical.dto.message;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonTypeName;
import net.ihe.gazelle.maestro.api.business.message.AskTransaction;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
        name = "AskTransaction",
        description = "Message sent when waiting for manual transaction."
)
@JsonTypeName(AskTransactionDTO.TYPE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AskTransactionDTO extends MessageDTO<AskTransaction> {

    @JsonIgnore
    public static final String TYPE = "ASK_TRANSACTION";

    public AskTransactionDTO() {
        super(new AskTransaction());
    }

    public AskTransactionDTO(AskTransaction message) {
        super(message);
    }

    @Override
    public Class<AskTransaction> getBusinessObjectClass() {
        return AskTransaction.class;
    }
}

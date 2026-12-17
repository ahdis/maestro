/*
 * Copyright 2025-2026 IHE International.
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

import net.ihe.gazelle.maestro.api.business.test.Test;

import java.io.Serializable;
import java.time.Instant;

/**
 * Marker interface for all messages used by Maestro.
 */
public interface Message extends Serializable {

    /**
     * Calculates the timeout instant based on the provided timeout duration.
     *
     * @param timeoutSeconds the timeout duration in seconds, or {@code null} to use the default timeout
     * @return the instant at which the timeout occurs
     */
    static Instant getTimeout(Long timeoutSeconds) {
        if (timeoutSeconds != null) {
            return Instant.now().plusSeconds(timeoutSeconds);
        } else {
            return Instant.now().plusMillis(Test.TEST_DEFAULT_TIMEOUT_MILLIS);
        }
    }
}

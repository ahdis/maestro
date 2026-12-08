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

package net.ihe.gazelle.maestro.validation.step.technical.handler;

import java.io.Serial;

/**
 * Adds HTTP status diagnostics without exposing validation response content.
 */
public final class ValidationHttpException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Creates an exception indicating that the validation service returned an
     * unexpected HTTP status, while preserving the underlying cause.
     *
     * @param status the HTTP status code returned by the validation service
     * @param cause the runtime exception that caused this failure
     */
    public ValidationHttpException(int status, RuntimeException cause) {
        super("Validation service returned HTTP " + status, cause);
    }
}

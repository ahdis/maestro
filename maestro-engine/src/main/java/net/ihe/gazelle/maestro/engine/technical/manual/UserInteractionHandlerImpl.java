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

package net.ihe.gazelle.maestro.engine.technical.manual;

import net.ihe.gazelle.maestro.api.business.MaestroObserver;
import net.ihe.gazelle.maestro.api.business.manual.UserInteractionHandler;
import net.ihe.gazelle.maestro.api.business.message.InteractWithUser;
import net.ihe.gazelle.maestro.api.business.message.UserInteractionCompleted;
import net.ihe.gazelle.maestro.api.business.test.SupportedInput;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Implementation of {@link UserInteractionHandler} that delegates user interaction
 * events to a {@link MaestroObserver}.
 */
public class UserInteractionHandlerImpl extends ManualStepHandler<UserInteractionCompleted> implements UserInteractionHandler {

   /**
    * Creates a new {@code UserInteractionHandlerImpl} using the specified observer.
    *
    * @param observer the {@link MaestroObserver} that will receive user interaction events
    */
   public UserInteractionHandlerImpl(MaestroObserver observer) {
      super(observer);
   }

   @Override
   public UserInteractionCompleted displayMessage(String interactionTitle, String message, long timeout, List<SupportedInput> supportedInputs) {
      CompletableFuture<UserInteractionCompleted> future = observer.interactWithUser(
            new InteractWithUser(interactionTitle, message, timeout).addSupportedInputs(supportedInputs)
      );

       return await(timeout, future,
               "Timeout while waiting for user",
               "Interrupted while waiting for user");
   }

   @Override
   public boolean isAvailable() {
      return true;
   }

}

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

package net.ihe.gazelle.maestro.engine.technical.manual;

import net.ihe.gazelle.maestro.api.business.MaestroObserver;
import net.ihe.gazelle.maestro.api.business.manual.UserInteractionHandler;
import net.ihe.gazelle.maestro.spi.business.Handler;
import net.ihe.gazelle.maestro.spi.technical.ConfigProvider;
import net.ihe.gazelle.maestro.spi.technical.HandlerContext;
import net.ihe.gazelle.maestro.spi.technical.HandlerFactory;
import net.ihe.gazelle.servicemetadata.api.business.ConsumedInterface;
import net.ihe.gazelle.servicemetadata.api.business.ConsumedInterfaceBuilder;
import net.ihe.gazelle.servicemetadata.api.business.HttpRestBinding;
import net.ihe.gazelle.servicemetadata.api.business.ProvidedInterface;

import java.util.ArrayList;
import java.util.List;

/**
 * Factory for creating UserInteractionHandler instances.
 */
public class UserInteractionHandlerFactory implements HandlerFactory {

    /**
     * Default constructor.
     */
    public UserInteractionHandlerFactory() {
        // Default constructor
    }

    @Override
    public Class<? extends Handler> getHandlerType() {
        return UserInteractionHandler.class;
    }

    @Override
    public Handler createHandler(HandlerContext handlerContext, ProvidedInterface providedInterface, ConfigProvider configProvider, MaestroObserver observer) throws IllegalArgumentException {
        return new UserInteractionHandlerImpl(observer);
    }

    @Override
    public List<ConsumedInterface> getConsumedInterfaces() {
        List <ConsumedInterface> consumedInterfaces = new ArrayList<>();
        consumedInterfaces.add(new ConsumedInterfaceBuilder()
                .setInterfaceName(UserInteractionHandler.INTERFACE_NAME)
                .setRequired(true)
                .addSupportedBinding(HttpRestBinding.TYPE)
                .addSupportedVersion(Handler.INTERNAL_SERVICE_VERSION)
                .build());
        return consumedInterfaces;
    }
}

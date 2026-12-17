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

package net.ihe.gazelle.maestro.quarkus.configuration;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import net.ihe.gazelle.maestro.api.business.grading.GradingHandler;
import net.ihe.gazelle.maestro.api.business.manual.TransactionHandler;
import net.ihe.gazelle.maestro.api.business.manual.UserInteractionHandler;
import net.ihe.gazelle.maestro.engine.technical.provider.ServiceRegistry;
import net.ihe.gazelle.maestro.spi.business.Handler;
import net.ihe.gazelle.servicemetadata.api.business.ProvidedInterfaceBuilder;
import net.ihe.gazelle.servicemetadata.api.business.Service;
import net.ihe.gazelle.servicemetadata.api.business.ServiceBuilder;
import net.ihe.gazelle.servicemetadata.api.business.WebSocketBindingBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Implementation of {@link ServiceRegistry} that uses a {@link ServiceRegistryDAO}
 * to retrieve services from the database and cache them locally.
 */
@ApplicationScoped
public class ServiceRegistryImpl implements ServiceRegistry {

    private static final String INTERNAL_SERVICE_ENDPOINT = "ws://localhost:8080/maestro";

    private final ServiceRegistryDAO serviceRegistryDAO;

    private final List<Service> services = new ArrayList<>();

    /**
     * Creates a new {@code ServiceRegistryImpl} using the specified {@link ServiceRegistryDAO}.
     *
     * @param serviceRegistryDAO the DAO used to load services from the database
     */
    @Inject
    public ServiceRegistryImpl(ServiceRegistryDAO serviceRegistryDAO) {
        this.serviceRegistryDAO = serviceRegistryDAO;
    }

    @Override
    public List<Service> getServices() {
        if (services.isEmpty()) {
            services.addAll(serviceRegistryDAO.getServices());
            addInternalServices();
        }
        return new ArrayList<>(services);
    }

    @Override
    public Service getService(String serviceName) {
        if (serviceName == null) {
            throw new IllegalArgumentException("service name is required");
        }
        return getServices().stream().filter(service -> serviceName.equals(service.getName()))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("No service with name " + serviceName));
    }

    private void addInternalServices() {
        addUserInteractionService();
        addTransactionService();
        addGradingService();
    }

    private void addUserInteractionService() {
        services.add(new ServiceBuilder()
                .setVersion(Handler.INTERNAL_SERVICE_VERSION)
                .setInstanceId("00001")
                .setReplicaId("001")
                .setName(UserInteractionHandler.SERVICE_NAME)
                .addProvidedInterfaceBuilder(new ProvidedInterfaceBuilder()
                        .setInterfaceVersion(Handler.INTERNAL_SERVICE_VERSION)
                        .setInterfaceName(UserInteractionHandler.INTERFACE_NAME)
                        .addBinding(
                                new WebSocketBindingBuilder()
                                        .setWebSocketUrl(INTERNAL_SERVICE_ENDPOINT)
                        )
                )
                .build()
        );
    }

    private void addTransactionService() {
        services.add(new ServiceBuilder()
                .setVersion(Handler.INTERNAL_SERVICE_VERSION)
                .setInstanceId("00002")
                .setReplicaId("002")
                .setName(TransactionHandler.SERVICE_NAME)
                .addProvidedInterfaceBuilder(new ProvidedInterfaceBuilder()
                        .setInterfaceVersion(Handler.INTERNAL_SERVICE_VERSION)
                        .setInterfaceName(TransactionHandler.INTERFACE_NAME)
                        .addBinding(
                                new WebSocketBindingBuilder()
                                        .setWebSocketUrl(INTERNAL_SERVICE_ENDPOINT)
                        )
                )
                .build()
        );
    }

    private void addGradingService() {
        services.add(new ServiceBuilder()
                .setVersion(Handler.INTERNAL_SERVICE_VERSION)
                .setInstanceId("00003")
                .setReplicaId("003")
                .setName(GradingHandler.SERVICE_NAME)
                .addProvidedInterfaceBuilder(new ProvidedInterfaceBuilder()
                        .setInterfaceVersion(Handler.INTERNAL_SERVICE_VERSION)
                        .setInterfaceName(GradingHandler.INTERFACE_NAME)
                        .addBinding(
                                new WebSocketBindingBuilder()
                                        .setWebSocketUrl(INTERNAL_SERVICE_ENDPOINT)
                        )
                )
                .build()
        );
    }
}

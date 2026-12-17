package net.ihe.gazelle.maestro.validation.step.technical.factory;

import com.sun.net.httpserver.HttpServer;
import net.ihe.gazelle.maestro.spi.technical.HandlerContext;
import net.ihe.gazelle.maestro.validation.step.technical.handler.ValidationHttpException;
import net.ihe.gazelle.maestro.validation.step.technical.handler.ValidationServiceHandler;
import net.ihe.gazelle.servicemetadata.api.business.HttpRestBinding;
import net.ihe.gazelle.servicemetadata.api.business.ProvidedInterface;
import net.ihe.gazelle.validation.v2.api.business.request.ValidationRequest;
import net.ihe.gazelle.validation.v2.client.TimeoutException;
import net.ihe.gazelle.validation.v2.client.ValidationServiceApiClientFactory;
import org.junit.jupiter.api.Test;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.util.List;
import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.*;

class ReleasedValidationClientTest {
    private ValidationServiceHandler handler(HttpServer server, String version, int readTimeoutMs) {
        ProvidedInterface provided = new ProvidedInterface();
        provided.setInterfaceName(ValidationServiceApiClientFactory.INTERFACE_NAME);
        provided.setInterfaceVersion(version);
        HttpRestBinding binding = new HttpRestBinding();
        binding.setServiceUrl("http://localhost:" + server.getAddress().getPort());
        provided.addBinding(binding);
        ValidationServiceHandlerFactory factory = new ValidationServiceHandlerFactory(() -> List.of(new ValidationServiceApiClientFactory()));
        return (ValidationServiceHandler) factory.createHandler(new HandlerContext("local-test"), provided,
                key -> key.endsWith("readTimeoutMs") ? String.valueOf(readTimeoutMs) : "1000", null);
    }

    @Test
    void reportsHttpStatusForBothReleasedApiVersionsWithoutResponseContent() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/", exchange -> {
            byte[] body = "private validation response".getBytes(java.nio.charset.StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(504, body.length);
            try (OutputStream output = exchange.getResponseBody()) { output.write(body); }
        });
        server.start();
        try {
            for (String version : List.of("1.0.0", "2.0.0")) {
                ValidationServiceHandler client = handler(server, version, 1000);
                ValidationHttpException failure = assertThrows(ValidationHttpException.class, client::getValidationProfiles);
                assertEquals("Validation service returned HTTP 504", failure.getMessage());
                assertNotNull(failure.getCause());
                if (version.equals("2.0.0")) {
                    ValidationRequest request = new ValidationRequest()
                            .setValidationProfileId("test-profile");
                    ValidationHttpException validationFailure = assertThrows(ValidationHttpException.class,
                            () -> client.validate(request));
                    assertEquals("Validation service returned HTTP 504", validationFailure.getMessage());
                }
            }
        } finally { server.stop(0); }
    }

    @Test
    void appliesConfiguredReadTimeoutUsingReleasedClientConstructors() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        CountDownLatch releaseResponse = new CountDownLatch(1);
        server.createContext("/", exchange -> {
            try {
                releaseResponse.await();
            } catch (InterruptedException _) {
                Thread.currentThread().interrupt();
            } finally {
                exchange.close();
            }
        });
        server.start();
        try {
            ValidationServiceHandler client = handler(server, "2.0.0", 30);
            TimeoutException failure = assertThrows(TimeoutException.class,
                    client::getValidationProfiles);
            assertTrue(failure.getMessage().contains("30"));
        } finally {
            releaseResponse.countDown();
            server.stop(0);
        }
    }
}

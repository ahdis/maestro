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
package net.ihe.gazelle.maestro.simulation.step.business;

import net.ihe.gazelle.maestro.api.business.manual.UserInteractionHandler;
import net.ihe.gazelle.maestro.api.business.manual.stub.UserInteractionHandlerStub;
import net.ihe.gazelle.maestro.api.business.message.UserInteractionCompleted;
import net.ihe.gazelle.maestro.api.business.property.BooleanProperty;
import net.ihe.gazelle.maestro.api.business.property.ByteArrayProperty;
import net.ihe.gazelle.maestro.api.business.property.Property;
import net.ihe.gazelle.maestro.api.business.property.PropertyBindingPayload;
import net.ihe.gazelle.maestro.api.business.property.StringProperty;
import net.ihe.gazelle.maestro.api.business.test.Step;
import net.ihe.gazelle.maestro.api.business.testreport.StepResult;
import net.ihe.gazelle.maestro.api.business.testreport.StepRunReport;
import net.ihe.gazelle.maestro.simulation.step.technical.dto.ReportSerializerImpl;
import net.ihe.gazelle.maestro.simulation.step.technical.handler.GazelleSimulationServiceHandler;
import net.ihe.gazelle.maestro.simulation.step.technical.mock.SimulationClientMock;
import net.ihe.gazelle.maestro.simulation.step.technical.record.SimulationStepOutputDissectorFactory;
import net.ihe.gazelle.maestro.spi.business.StepDefinition;
import net.ihe.gazelle.maestro.spi.business.StepExecutor;
import net.ihe.gazelle.maestro.spi.business.StepRun;
import net.ihe.gazelle.maestro.spi.technical.StepExecutorFactory;
import net.ihe.gazelle.simulation.business.callback.Result;
import net.ihe.gazelle.simulation.business.callback.Role;
import net.ihe.gazelle.simulation.business.callback.SimulationReport;
import net.ihe.gazelle.simulation.business.callback.TransactionReport;
import net.ihe.gazelle.simulation.business.sequence.ServiceUnavailableException;
import net.ihe.gazelle.simulation.business.sequence.SimulationSequence;
import net.ihe.gazelle.simulation.business.sequence.SupportedParameter;
import net.ihe.gazelle.simulation.business.setup.AdditionalInstructions;
import net.ihe.gazelle.simulation.business.setup.AlreadyRunningException;
import net.ihe.gazelle.simulation.business.setup.InvalidParameterValueException;
import net.ihe.gazelle.simulation.business.setup.MissingRequiredParameterException;
import net.ihe.gazelle.simulation.business.setup.Parameter;
import net.ihe.gazelle.simulation.business.setup.ParameterType;
import net.ihe.gazelle.simulation.business.setup.SimulationRequest;
import net.ihe.gazelle.simulation.business.setup.UnknownSimulationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.ServiceLoader;

import static org.junit.jupiter.api.Assertions.*;

class SimulationStepExecutorTest {

   private final SimulationClientMock client = new SimulationClientMock();
   private final SimulationHandler handler = new GazelleSimulationServiceHandler(client);
   private final UserInteractionHandler interaction = new UserInteractionHandlerStub();
   private final SimulationStepExecutor runner = new SimulationStepExecutor(handler, interaction, new ReportSerializerImpl());

   @BeforeEach
   void registerSequence() {
      client.setSequences(getSimulationSequences());
   }

   @Test
   void discoversAndExecutesTypedSimulationParameters() {
      StepExecutorFactory factory = ServiceLoader.load(StepExecutorFactory.class).stream()
            .map(ServiceLoader.Provider::get)
            .filter(provider -> SimulationStepDefinition.TYPE.equals(provider.getSupportedStep()))
            .findFirst().orElseThrow();
      StepDefinition definition = factory.getStepDefinition().orElseThrow();
      assertEquals(factory.getSupportedStep(), definition.getType());
      assertFalse(definition.acceptsAdditionalInputs());
      assertTrue(definition.supportsTimeout());
      assertEquals(new SimulationStepDefinition().getOutputsDefinition(), definition.getOutputsDefinition());
      Step sequence = step().setType(definition.getType()).setTimeout(45000L);
      client.setReport(simulationReport(Result.PASSED));
      StepExecutor executor = factory.createStepExecutor(sequence, Map.of(
            "svc", handler, UserInteractionHandler.SERVICE_NAME, interaction));

      StepRunReport report = executor.execute(new StepRun(sequence, List.of()));

      assertEquals(StepResult.PASSED, report.getResult(), () -> report.getUnexpectedErrors().toString());
      assertTrue(report.getUnexpectedErrors().isEmpty(), () -> report.getUnexpectedErrors().toString());
      SimulationRequest request = client.getRequests().getFirst();
      assertEquals("SEQ-1", request.getSequenceId());
      assertEquals(45, request.getTimeoutSeconds());
      assertEquals(List.of("v", "true", "ZGF0YQ=="),
            request.getSimulationParameters().stream().map(Parameter::getValue).toList());
      assertEquals(sequence.getType(), report.getType());
      assertTrue(new SimulationStepOutputDissectorFactory().supports(report));
      ByteArrayProperty file = report.getOutput(SimulationStepDefinition.REPORT);
      assertEquals("application/json", file.getMimeType());
      assertEquals("simulation-report.json", file.getFileName());

      client.setSequences(List.of());
      StepRunReport failure = executor.execute(new StepRun(sequence, List.of()));
      assertEquals("UnknownSequenceException", failure.getUnexpectedErrors().getFirst().getName());
      assertEquals(sequence.getType(), failure.getType());
      assertEquals(1, client.getRequests().size());
   }

   @Test
   void showsInstructionsAndReturnsOutputsWhenSimulationPasses() {
      List<String> messages = new ArrayList<>();
      UserInteractionHandler user = new UserInteractionHandlerStub() {
         @Override
         public UserInteractionCompleted displayMessage(String title, String message, long timeout) {
            assertEquals("Execution paused", title);
            assertEquals(1000L, timeout);
            messages.add(message);
            return new UserInteractionCompleted();
         }
      };
      Parameter parameter = new Parameter().setName("status").setValue("ready");
      client.setInstructions(new AdditionalInstructions().setInstruction("Do this").setParameters(List.of(parameter)));
      client.setReport(simulationReport(Result.PASSED));
      SimulationStepExecutor executor = new SimulationStepExecutor(handler, user, new ReportSerializerImpl());

      StepRunReport report = executor.execute(stepRun());

      assertEquals(List.of("Do this\nname : status\nvalue : ready\n"), messages);
      assertEquals(StepResult.PASSED, report.getResult());
      assertEquals("Simulation", report.getStepName());
      assertEquals(SimulationStepDefinition.TYPE, report.getType());
      assertEquals(SimulationStepDefinition.REPORT, report.getOutputs().getFirst().getName());
      StringProperty propertyBinding = report.getOutput(PropertyBindingPayload.PROPERTY_NAME);
      assertNotNull(propertyBinding);
   }

   @Test
   void returnsFailedWhenSimulationFails() {
      client.setReport(simulationReport(Result.FAILED));

      StepRunReport report = runner.execute(stepRun());

      assertEquals(StepResult.FAILED, report.getResult());
      assertTrue(report.getUnexpectedErrors().isEmpty(), () -> report.getUnexpectedErrors().toString());
   }

   private static List<RuntimeException> simulationErrors() {
      return List.of(
            new ServiceUnavailableException("down"),
            new MissingRequiredParameterException("missing"),
            new InvalidParameterValueException("invalid"),
            new UnknownSimulationException("unknown sim"),
            new AlreadyRunningException("running"),
            new RuntimeException("oops"));
   }

   @ParameterizedTest
   @MethodSource("simulationErrors")
   void reportsSimulationError(RuntimeException failure) {
      client.setFailure(failure);

      StepRunReport report = runner.execute(stepRun());

      assertEquals(StepResult.UNDEFINED, report.getResult());
      assertEquals(failure.getClass().getSimpleName(), report.getUnexpectedErrors().getFirst().getName());
   }

   @Test
   void rejectsUnknownSequenceBeforeSimulation() {
      client.setSequences(List.of());
      StepRunReport report = runner.execute(stepRun());
      assertEquals("UnknownSequenceException", report.getUnexpectedErrors().getFirst().getName());
      assertTrue(client.getRequests().isEmpty());
   }

   @Test
   void reportsInvalidSequenceIdType() {
      Step invalidStep = step().setProperties(List.of(
            new StringProperty(SimulationStepDefinition.SIMULATION_SERVICE, "svc"),
            new StringProperty(SimulationStepDefinition.SEQUENCE_ID, 2)
      ));
      StepRunReport report = runner.execute(new StepRun(invalidStep, List.of()));
      assertEquals("ClassCastException", report.getUnexpectedErrors().getFirst().getName());
   }

   @Test
   void reportsTimeoutWhenNoReportArrives() {
      StepRunReport report = runner.execute(stepRun());
      assertEquals("TimeoutRuntimeException", report.getUnexpectedErrors().getFirst().getName());
   }

   private SimulationReport simulationReport(Result result) {
      TransactionReport transaction = new TransactionReport().setTransaction("Send").setStandards(List.of("FHIR"))
            .setInitiator(new Role().setName("Source").setSimulated(true))
            .setResponder(new Role().setName("Receiver")).setResult(result);
      return new SimulationReport().setSequenceId("SEQ-1").setDateTime(Instant.now())
            .setUuid("e1f3b8c5-82d7-4885-9015-0d38b7457203").setServiceName("svc").setServiceVersion("1.0")
            .setTransactionReports(List.of(transaction)).setResult(result);
   }

   private Step step() {
      return new Step()
            .setName("Simulation")
            .setType(SimulationStepDefinition.TYPE)
            .setTimeout(1000L)
            .setProperties(List.of(
                  new StringProperty(SimulationStepDefinition.SIMULATION_SERVICE, "svc"),
                  new StringProperty(SimulationStepDefinition.SEQUENCE_ID, "SEQ-1"),
                  new StringProperty("p-text", "v"),
                  new BooleanProperty("p-bool", true),
                  new ByteArrayProperty("p-file", "data".getBytes(StandardCharsets.UTF_8))
            ));
   }

   private StepRun stepRun() {
      List<Property> inputs = List.of(
            new StringProperty("p-text", "v"),
            new BooleanProperty("p-bool", true),
            new ByteArrayProperty("p-file", "data".getBytes(StandardCharsets.UTF_8))
      );
      return new StepRun(step(), inputs);
   }

   private List<SimulationSequence> getSimulationSequences() {
      return List.of(new SimulationSequence()
            .setId("SEQ-1")
            .setSupportedParameters(List.of(
                  new SupportedParameter().setName("p-text").setType(ParameterType.TEXT),
                  new SupportedParameter().setName("p-bool").setType(ParameterType.BOOLEAN),
                  new SupportedParameter().setName("p-file").setType(ParameterType.FILE)
            ))
      );
   }
}

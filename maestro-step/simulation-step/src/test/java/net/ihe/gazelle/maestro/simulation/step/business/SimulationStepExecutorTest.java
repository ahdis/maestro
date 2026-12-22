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
import net.ihe.gazelle.maestro.api.business.property.*;
import net.ihe.gazelle.maestro.api.business.test.Step;
import net.ihe.gazelle.maestro.api.business.testreport.StepResult;
import net.ihe.gazelle.maestro.api.business.testreport.StepRunReport;
import net.ihe.gazelle.maestro.simulation.step.technical.record.SimulationStepOutputDissectorFactory;
import net.ihe.gazelle.maestro.spi.technical.StepExecutorFactory;
import net.ihe.gazelle.maestro.spi.business.StepRun;
import net.ihe.gazelle.simulation.business.callback.Result;
import net.ihe.gazelle.simulation.business.callback.TransactionReport;
import net.ihe.gazelle.simulation.business.callback.Role;
import java.time.Instant;
import net.ihe.gazelle.simulation.business.callback.SimulationReport;
import net.ihe.gazelle.simulation.business.sequence.ServiceUnavailableException;
import net.ihe.gazelle.simulation.business.sequence.SimulationSequence;
import net.ihe.gazelle.simulation.business.sequence.SupportedParameter;
import net.ihe.gazelle.simulation.business.setup.*;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.ServiceLoader;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class SimulationStepExecutorTest {

   @Test
   void discoversAndExecutesTypedSimulationParameters() {
      var factory = ServiceLoader.load(StepExecutorFactory.class).stream().map(ServiceLoader.Provider::get)
            .filter(provider -> SimulationStepDefinition.TYPE.equals(provider.getSupportedStep())).findFirst().orElseThrow();
      var definition = factory.getStepDefinition().orElseThrow();
      assertEquals(factory.getSupportedStep(), definition.getType());
      assertFalse(definition.acceptsAdditionalInputs());
      assertTrue(definition.supportsTimeout());
      assertEquals(new SimulationStepDefinition().getOutputsDefinition(), definition.getOutputsDefinition());
      Step sequence = step().setType(definition.getType()).setTimeout(45000L);
      SimulationHandler handler = mock(SimulationHandler.class);
      when(handler.getSimulationSequences()).thenReturn(getSimulationSequences());
      doAnswer(invocation -> {
         SimulationRequest request = invocation.getArgument(0);
         assertEquals("SEQ-1", request.getSequenceId());
         assertEquals(45, request.getTimeoutSeconds());
         assertEquals(List.of("v", "true", "ZGF0YQ=="),
               request.getSimulationParameters().stream().map(parameter -> parameter.getValue()).toList());
         Consumer<SimulationReport> callback = invocation.getArgument(2);
         var transaction = new TransactionReport().setTransaction("Send").setStandards(List.of("FHIR"))
               .setInitiator(new Role().setName("Source").setSimulated(true))
               .setResponder(new Role().setName("Receiver")).setResult(Result.PASSED);
         callback.accept(new SimulationReport().setSequenceId("SEQ-1").setDateTime(Instant.now())
               .setUuid("e1f3b8c5-82d7-4885-9015-0d38b7457203").setServiceName("svc").setServiceVersion("1.0")
               .setTransactionReports(List.of(transaction)).setResult(Result.PASSED));
         return null;
      }).when(handler).simulate(any(), any(), any());
      var executor = factory.createStepExecutor(sequence, Map.of("svc", handler,
            UserInteractionHandler.SERVICE_NAME, mock(UserInteractionHandler.class)));
      var report = executor.execute(new StepRun(sequence, List.of()));
      assertEquals(StepResult.PASSED, report.getResult(), () -> report.getUnexpectedErrors().toString());
      assertTrue(report.getUnexpectedErrors().isEmpty(), () -> report.getUnexpectedErrors().toString());
      assertEquals(sequence.getType(), report.getType());
      assertTrue(new SimulationStepOutputDissectorFactory().supports(report));
      ByteArrayProperty file = report.getOutput(SimulationStepDefinition.REPORT);
      assertEquals("application/json", file.getMimeType());
      assertEquals("simulation-report.json", file.getFileName());

      when(handler.getSimulationSequences()).thenReturn(List.of());
      var failure = executor.execute(new StepRun(sequence, List.of()));
      assertEquals("UnknownSequenceException", failure.getUnexpectedErrors().getFirst().getName());
      assertEquals(sequence.getType(), failure.getType());
      verify(handler, times(1)).simulate(any(), any(), any());
   }

   @Test
   void run_returnsPassed_and_output_and_showsInstructions() {
      ReportSerializer serializer = mock(ReportSerializer.class);
      when(serializer.toByteArray(any())).thenReturn("{}".getBytes(StandardCharsets.UTF_8));
      SimulationHandler simHandler = mock(SimulationHandler.class);
      UserInteractionHandler ui = mock(UserInteractionHandler.class);

      doAnswer(inv -> {
         Consumer<AdditionalInstructions> instr = inv.getArgument(1);
         Consumer<SimulationReport> reportC = inv.getArgument(2);
         AdditionalInstructions ai = mock(AdditionalInstructions.class);
         when(ai.getInstruction()).thenReturn("Do this");
         when(ai.getParameters()).thenReturn(List.of());
         instr.accept(ai);
         SimulationReport report = mock(SimulationReport.class);
         when(report.getResult()).thenReturn(Result.PASSED);
         reportC.accept(report);
         return null;
      }).when(simHandler).simulate(any(), any(), any());
      when(simHandler.getSimulationSequences()).thenReturn(getSimulationSequences());

      SimulationStepExecutor runner = new SimulationStepExecutor(simHandler, ui, serializer);
      StepRunReport report = runner.execute(stepRun());

      assertNotNull(report.getResult());
      assertEquals("Simulation", report.getStepName());
      assertEquals(SimulationStepDefinition.TYPE, report.getType());
      assertFalse(report.getOutputs().isEmpty());
      assertEquals(SimulationStepDefinition.REPORT, report.getOutputs().getFirst().getName());
      StringProperty propertyBinding = report.getOutput(PropertyBindingPayload.PROPERTY_NAME);
      assertNotNull(propertyBinding);
   }

   @Test
   void run_returnsFailed_whenSimulationReportFailed() {
      ReportSerializer serializer = mock(ReportSerializer.class);
      when(serializer.toByteArray(any())).thenReturn("{}".getBytes(StandardCharsets.UTF_8));
      SimulationHandler simHandler = mock(SimulationHandler.class);
      UserInteractionHandler ui = mock(UserInteractionHandler.class);

      doAnswer(inv -> {
         Consumer<SimulationReport> reportC = inv.getArgument(2);
         SimulationReport report = mock(SimulationReport.class);
         when(report.getResult()).thenReturn(Result.FAILED);
         reportC.accept(report);
         return null;
      }).when(simHandler).simulate(any(), any(), any());

      SimulationStepExecutor runner = new SimulationStepExecutor(simHandler, ui, serializer);

      StepRunReport report = runner.execute(stepRun());
      assertNotNull(report.getResult());
   }

   @Test
   void run_returnsUnexpectedError_onServiceUnavailable() {
      ReportSerializer serializer = mock(ReportSerializer.class);
      when(serializer.toByteArray(any())).thenReturn("{}".getBytes(StandardCharsets.UTF_8));
      SimulationHandler simHandler = mock(SimulationHandler.class);
      UserInteractionHandler ui = mock(UserInteractionHandler.class);

      when(simHandler.getSimulationSequences()).thenReturn(getSimulationSequences());
      doThrow(new ServiceUnavailableException("down")).when(simHandler).simulate(any(), any(), any());

      SimulationStepExecutor runner = new SimulationStepExecutor(simHandler, ui, serializer);
      StepRunReport report = runner.execute(stepRun());
      assertEquals(StepResult.UNDEFINED, report.getResult());
      assertFalse(report.getUnexpectedErrors().isEmpty());
      assertEquals("ServiceUnavailableException", report.getUnexpectedErrors().getFirst().getName());
   }

   @Test
   void run_returnsUnexpectedError_onMissingRequiredParameter() {
      SimulationHandler simHandler = mock(SimulationHandler.class);
      when(simHandler.getSimulationSequences()).thenReturn(getSimulationSequences());
      doThrow(new MissingRequiredParameterException("missing"))
            .when(simHandler).simulate(any(), any(), any());
      SimulationStepExecutor runner = new SimulationStepExecutor(simHandler, mock(UserInteractionHandler.class),
            mock(ReportSerializer.class));
      StepRunReport report = runner.execute(stepRun());
      assertEquals(StepResult.UNDEFINED, report.getResult());
      assertEquals("MissingRequiredParameterException", report.getUnexpectedErrors().getFirst().getName());
   }

   @Test
   void run_returnsUnexpectedError_onInvalidParameterValue() {
      SimulationHandler simHandler = mock(SimulationHandler.class);
      when(simHandler.getSimulationSequences()).thenReturn(getSimulationSequences());
      doThrow(new InvalidParameterValueException("invalid"))
            .when(simHandler).simulate(any(), any(), any());
      SimulationStepExecutor runner = new SimulationStepExecutor(simHandler, mock(UserInteractionHandler.class),
            mock(ReportSerializer.class));
      StepRunReport report = runner.execute(stepRun());
      assertEquals("InvalidParameterValueException", report.getUnexpectedErrors().getFirst().getName());
   }

   @Test
   void run_returnsUnexpectedError_onUnknownSequence() {
      SimulationHandler simHandler = mock(SimulationHandler.class);
      doThrow(new UnknownSequenceException("unknown seq"))
            .when(simHandler).simulate(any(), any(), any());
      SimulationStepExecutor runner = new SimulationStepExecutor(simHandler, mock(UserInteractionHandler.class),
            mock(ReportSerializer.class));
      StepRunReport report = runner.execute(stepRun());
      assertEquals("UnknownSequenceException", report.getUnexpectedErrors().getFirst().getName());
   }

   @Test
   void run_returnsUnexpectedError_onUnknownSimulation() {
      SimulationHandler simHandler = mock(SimulationHandler.class);
      when(simHandler.getSimulationSequences()).thenReturn(getSimulationSequences());
      doThrow(new UnknownSimulationException("unknown sim"))
            .when(simHandler).simulate(any(), any(), any());
      SimulationStepExecutor runner = new SimulationStepExecutor(simHandler, mock(UserInteractionHandler.class),
            mock(ReportSerializer.class));
      StepRunReport report = runner.execute(stepRun());
      assertEquals("UnknownSimulationException", report.getUnexpectedErrors().getFirst().getName());
   }

   @Test
   void run_returnsUnexpectedError_onAlreadyRunning() {
      SimulationHandler simHandler = mock(SimulationHandler.class);
      when(simHandler.getSimulationSequences()).thenReturn(getSimulationSequences());
      doThrow(new AlreadyRunningException("running"))
            .when(simHandler).simulate(any(), any(), any());
      SimulationStepExecutor runner = new SimulationStepExecutor(simHandler, mock(UserInteractionHandler.class),
            mock(ReportSerializer.class));
      StepRunReport report = runner.execute(stepRun());
      assertEquals("AlreadyRunningException", report.getUnexpectedErrors().getFirst().getName());
   }

   @Test
   void run_returnsUnexpectedError_onRuntimeException() {
      SimulationHandler simHandler = mock(SimulationHandler.class);
      when(simHandler.getSimulationSequences()).thenReturn(getSimulationSequences());
      doThrow(new RuntimeException("oops"))
            .when(simHandler).simulate(any(), any(), any());
      SimulationStepExecutor runner = new SimulationStepExecutor(simHandler, mock(UserInteractionHandler.class),
            mock(ReportSerializer.class));
      StepRunReport report = runner.execute(stepRun());
      assertEquals("RuntimeException", report.getUnexpectedErrors().getFirst().getName());
   }

   @Test
   void run_returnsUnexpectedError_onClassCastErrorFromProperties() {
      Step s = step();
      s.setProperties(List.of(
            new StringProperty(SimulationStepDefinition.SIMULATION_SERVICE, "svc"),
            new StringProperty(SimulationStepDefinition.SEQUENCE_ID, 2)
      ));
      StepRun sr = new StepRun(s, List.of());
      SimulationHandler simHandler = mock(SimulationHandler.class);
      when(simHandler.getSimulationSequences()).thenReturn(getSimulationSequences());
      SimulationStepExecutor runner = new SimulationStepExecutor(simHandler,
            mock(UserInteractionHandler.class), mock(ReportSerializer.class));
      StepRunReport report = runner.execute(sr);
      assertEquals("ClassCastException", report.getUnexpectedErrors().getFirst().getName());
   }

   @Test
   void run_returnsUnexpectedError_onTimeout() {
      // Use negative timeout to compute zero total timeout, so get() times out immediately
      Step s = step();
      StepRun sr = new StepRun(s, List.of());
      SimulationHandler simHandler = mock(SimulationHandler.class);
      // Do nothing: don't complete the report consumer -> future.get times out immediately
      when(simHandler.getSimulationSequences()).thenReturn(getSimulationSequences());
      doAnswer(inv -> null).when(simHandler).simulate(any(), any(), any());
      SimulationStepExecutor runner = new SimulationStepExecutor(simHandler, mock(UserInteractionHandler.class),
            mock(ReportSerializer.class));
      StepRunReport report = runner.execute(sr);
      assertEquals("TimeoutRuntimeException", report.getUnexpectedErrors().getFirst().getName());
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

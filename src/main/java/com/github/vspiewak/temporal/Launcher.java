package com.github.vspiewak.temporal;

import com.github.vspiewak.temporal.workflows.BashWorkflow;
import com.github.vspiewak.temporal.workflows.CheckRepositoriesWorkflow;
import io.temporal.api.common.v1.WorkflowExecution;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowFailedException;
import io.temporal.client.WorkflowOptions;
import io.temporal.client.WorkflowStub;
import io.temporal.worker.WorkerFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class Launcher {

  private final WorkflowClient client;
  private final WorkerFactory workerFactory;
  private final ConfigurableApplicationContext context;

  @Value("${cmd:#{null}}")
  private Optional<String> cmd;

  @Value("${report:#{null}}")
  private Optional<String> report;

  @EventListener(ApplicationReadyEvent.class)
  public void onReady() {

    if (cmd.isEmpty() && report.isEmpty()) {
      log.info("No --cmd or --report provided, running in worker mode");
      return;
    }

    // The starter's workers also start on ApplicationReadyEvent, and listener
    // ordering is undefined — waiting for the result here could block them
    // from ever starting.
    Thread launcher = new Thread(this::launch, "bash-launcher");
    launcher.start();

  }

  private void launch() {

    WorkflowStub stub;
    WorkflowExecution execution;

    if (cmd.isPresent()) {

      WorkflowOptions options = WorkflowOptions.newBuilder()
          .setTaskQueue("DefaultTaskQueue")
          .build();

      BashWorkflow workflow = client.newWorkflowStub(BashWorkflow.class, options);
      execution = WorkflowClient.start(workflow::run, cmd.get());
      stub = WorkflowStub.fromTyped(workflow);

    } else {

      // meaningful parent id → children display as check-repos-<username>/<repo>
      WorkflowOptions options = WorkflowOptions.newBuilder()
          .setTaskQueue("DefaultTaskQueue")
          .setWorkflowId(String.format("check-repos-%s", report.get()))
          .build();

      CheckRepositoriesWorkflow workflow = client.newWorkflowStub(CheckRepositoriesWorkflow.class, options);
      execution = WorkflowClient.start(workflow::run, report.get());
      stub = WorkflowStub.fromTyped(workflow);

    }

    log.info("🚀  Started workflow {} ({})", execution.getWorkflowId(), execution.getRunId());

    final int exitCode = awaitResult(stub);

    // stop the pollers before closing the context, or they wake up
    // on a dead gRPC channel and log a scary (but harmless) WARN
    workerFactory.shutdownNow();
    workerFactory.awaitTermination(3, TimeUnit.SECONDS);

    System.exit(SpringApplication.exit(context, () -> exitCode));

  }

  private int awaitResult(WorkflowStub stub) {
    try {
      List<?> output = stub.getResult(List.class);
      log.info("🏁  Workflow completed, {} line(s) of output", output.size());
      return 0;
    } catch (WorkflowFailedException e) {
      log.error("💥  Workflow failed: {}", e.getCause() != null ? e.getCause().getMessage() : e.getMessage());
      return 1;
    }
  }

}

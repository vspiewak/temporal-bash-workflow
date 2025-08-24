package com.github.vspiewak.temporal;

import io.temporal.activity.ActivityOptions;
import io.temporal.failure.ApplicationFailure;
import io.temporal.workflow.Workflow;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;

import java.time.Duration;

@Slf4j
public class BashWorkflowImpl implements BashWorkflow {

  ActivityOptions options = ActivityOptions.newBuilder()
      .setStartToCloseTimeout(Duration.ofSeconds(10))
      .build();

  private final BashActivities activities = Workflow.newActivityStub(BashActivities.class, options);

  @Override
  public String run(String cmd) throws ApplicationFailure {

    String workflowId = Workflow.getInfo().getWorkflowId();
    String runId = Workflow.getInfo().getRunId();

    MDC.put("workflowId", workflowId);

    log.info("[{}] 🚀 Starting", runId);

    int exitCode =  activities.execute(cmd);

    log.info("[{}] 🏁 Exit code: {}\n", runId, exitCode);

    if (exitCode != 0) {
      throw ApplicationFailure.newNonRetryableFailure(
          "script exit code " + exitCode,
          "MigrationFailure"
      );
    }

    return "ok";

  }
}
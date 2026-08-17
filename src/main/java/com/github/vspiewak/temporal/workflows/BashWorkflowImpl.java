package com.github.vspiewak.temporal.workflows;

import com.github.vspiewak.temporal.activities.BashActivities;
import com.github.vspiewak.temporal.activities.BashReturn;
import io.temporal.activity.ActivityOptions;
import io.temporal.failure.ApplicationFailure;
import io.temporal.spring.boot.WorkflowImpl;
import io.temporal.workflow.Workflow;
import org.slf4j.Logger;
import org.slf4j.MDC;

import java.time.Duration;
import java.util.List;

@WorkflowImpl(taskQueues = "DefaultTaskQueue")
public class BashWorkflowImpl implements BashWorkflow {

  private static final Logger log = Workflow.getLogger(BashWorkflowImpl.class);

  ActivityOptions options = ActivityOptions.newBuilder()
      .setStartToCloseTimeout(Duration.ofSeconds(60 * 20))
      .build();

  private final BashActivities activities = Workflow.newActivityStub(BashActivities.class, options);

  @Override
  public List<String> run(String cmd) throws ApplicationFailure {

    String workflowId = Workflow.getInfo().getWorkflowId();
    String runId = Workflow.getInfo().getRunId();

    MDC.put("workflowId", workflowId);

    log.info("[{}] 🚀  Starting {}", runId, cmd);

    BashReturn ret =  activities.execute(cmd);

    log.info("[{}] 🏁  Exit code: {}\n", runId, ret.exitCode());

    if (ret.exitCode() != 0) {
      throw ApplicationFailure.newNonRetryableFailure(
          "script exit code " + ret.exitCode(),
          "MigrationFailure"
      );
    }

    return ret.output();

  }
}
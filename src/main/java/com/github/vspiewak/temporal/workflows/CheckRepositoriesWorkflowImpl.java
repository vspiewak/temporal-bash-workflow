package com.github.vspiewak.temporal.workflows;

import com.github.vspiewak.temporal.activities.BashActivities;
import com.github.vspiewak.temporal.activities.BashReturn;
import com.github.vspiewak.temporal.activities.MarkdownActivities;
import io.temporal.activity.ActivityOptions;
import io.temporal.failure.ApplicationFailure;
import io.temporal.spring.boot.WorkflowImpl;
import io.temporal.workflow.Async;
import io.temporal.workflow.ChildWorkflowOptions;
import io.temporal.workflow.Promise;
import io.temporal.workflow.Workflow;
import org.slf4j.Logger;
import org.slf4j.MDC;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@WorkflowImpl(taskQueues = "DefaultTaskQueue")
public class CheckRepositoriesWorkflowImpl implements CheckRepositoriesWorkflow {

  private static final Logger log = Workflow.getLogger(CheckRepositoriesWorkflowImpl.class);

  ActivityOptions options = ActivityOptions.newBuilder()
      .setStartToCloseTimeout(Duration.ofSeconds(60 * 20))
      .build();

  private final BashActivities activities = Workflow.newActivityStub(BashActivities.class, options);

  private final MarkdownActivities markdownActivities = Workflow.newActivityStub(MarkdownActivities.class, options);

  @Override
  public List<String> run(String username) throws ApplicationFailure {

    var workflowId = Workflow.getInfo().getWorkflowId();

    MDC.put("workflowId", workflowId);

    // discovery
    var cmd = String.format("gh repo list %s --limit 1000 --json name --jq '.[].name' ", username);
    BashReturn ret = activities.execute(cmd);

    if (ret.exitCode() != 0) {
      throw ApplicationFailure.newNonRetryableFailure(
          String.format("gh repo returned an error %d", ret.exitCode()),
          "BashFailure"
      );
    }

    var repos = ret.output();

    log.info("🔎  Found {} repositories, checking in parallel", repos.size());

    // fan-out : one child workflow per repository
    var promises = new ArrayList<Promise<CheckRepositoryResult>>();

    repos.forEach(
        repoName -> {

          var childId = String.format("%s/%s", workflowId, repoName);

          CheckRepositoryWorkflow child = Workflow.newChildWorkflowStub(
              CheckRepositoryWorkflow.class,
              ChildWorkflowOptions.newBuilder().setWorkflowId(childId).build());

          promises.add(Async.function(child::run, username, repoName));

        });

    // fan-in : each get() waits for its child — one failing repository hurts nobody else
    var results = new ArrayList<CheckRepositoryResult>();

    for (int i = 0; i < repos.size(); i++) {
      try {
        results.add(promises.get(i).get());
      } catch (RuntimeException e) {
        results.add(CheckRepositoryResult.failed(repos.get(i)));
      }
    }

    // report
    var reportPath = markdownActivities.toMarkdown(username, results);

    log.info("🏁  {} repositories checked", results.size());
    log.info("👉  report available @ {}", reportPath);

    return results.stream()
        .map(r -> String.format("%s : %s", r.repository(), r.ok() ? r.defaultBranch() : "❌"))
        .toList();

  }

}

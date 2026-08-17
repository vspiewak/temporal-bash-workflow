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

@WorkflowImpl(taskQueues = "DefaultTaskQueue")
public class CheckRepositoryWorkflowImpl implements CheckRepositoryWorkflow {

  private static final Logger log = Workflow.getLogger(CheckRepositoryWorkflowImpl.class);

  ActivityOptions options = ActivityOptions.newBuilder()
      .setStartToCloseTimeout(Duration.ofSeconds(60))
      .build();

  private final BashActivities activities = Workflow.newActivityStub(BashActivities.class, options);

  @Override
  public CheckRepositoryResult run(String username, String repository) throws ApplicationFailure {

    MDC.put("workflowId", Workflow.getInfo().getWorkflowId());

    log.info("🔎  Checking {}/{}", username, repository);

    var defaultBranchCmd = String.format("gh api repos/%s/%s --jq '.default_branch'", username, repository);
    BashReturn defaultBranchRet = activities.execute(defaultBranchCmd);

    if (defaultBranchRet.exitCode() != 0) {
      throw ApplicationFailure.newNonRetryableFailure(
          String.format("gh api returned an error %d", defaultBranchRet.exitCode()),
          "BashFailure"
      );
    }

    var branchesCmd = String.format("gh api repos/%s/%s/branches --paginate --jq '.[].name'", username, repository);
    BashReturn branchesRet = activities.execute(branchesCmd);

    if (branchesRet.exitCode() != 0) {
      throw ApplicationFailure.newNonRetryableFailure(
          String.format("gh api returned an error %d", branchesRet.exitCode()),
          "BashFailure"
      );
    }

    var defaultBranch = defaultBranchRet.output().getLast();
    var branches = branchesRet.output();

    log.info("✅  {}/{} : default '{}', {} branch(es)", username, repository, defaultBranch, branches.size());

    return new CheckRepositoryResult(repository, true, defaultBranch, branches);

  }

}

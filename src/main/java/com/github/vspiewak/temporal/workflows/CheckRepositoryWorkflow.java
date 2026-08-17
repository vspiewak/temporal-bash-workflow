package com.github.vspiewak.temporal.workflows;

import io.temporal.failure.ApplicationFailure;
import io.temporal.workflow.WorkflowInterface;
import io.temporal.workflow.WorkflowMethod;

@WorkflowInterface
public interface CheckRepositoryWorkflow {

  @WorkflowMethod
  CheckRepositoryResult run(String username, String repository) throws ApplicationFailure;

}

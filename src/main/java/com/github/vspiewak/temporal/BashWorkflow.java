package com.github.vspiewak.temporal;

import io.temporal.failure.ApplicationFailure;
import io.temporal.workflow.WorkflowInterface;
import io.temporal.workflow.WorkflowMethod;

@WorkflowInterface
public interface BashWorkflow {

  @WorkflowMethod
  String run(String cmd) throws ApplicationFailure;

}
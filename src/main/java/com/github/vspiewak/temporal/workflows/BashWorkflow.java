package com.github.vspiewak.temporal.workflows;

import io.temporal.failure.ApplicationFailure;
import io.temporal.workflow.WorkflowInterface;
import io.temporal.workflow.WorkflowMethod;

import java.util.List;

@WorkflowInterface
public interface BashWorkflow {

  @WorkflowMethod
  List<String> run(String cmd) throws ApplicationFailure;

}
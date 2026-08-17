package com.github.vspiewak.temporal.workflows;

import io.temporal.failure.ApplicationFailure;
import io.temporal.workflow.WorkflowInterface;
import io.temporal.workflow.WorkflowMethod;

import java.util.List;

@WorkflowInterface
public interface CheckRepositoriesWorkflow {

  @WorkflowMethod
  List<String> run(String username) throws ApplicationFailure;

}
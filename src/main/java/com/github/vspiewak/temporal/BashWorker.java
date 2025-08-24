package com.github.vspiewak.temporal;

import io.temporal.client.WorkflowClient;
import io.temporal.serviceclient.WorkflowServiceStubs;
import io.temporal.worker.Worker;
import io.temporal.worker.WorkerFactory;

public class BashWorker {

  public static void main(String[] args) {

    WorkflowServiceStubs service = WorkflowServiceStubs.newLocalServiceStubs();
    WorkflowClient client = WorkflowClient.newInstance(service);
    WorkerFactory factory = WorkerFactory.newInstance(client);

    Worker worker = factory.newWorker("bash-task-queue");
    worker.registerWorkflowImplementationTypes(BashWorkflowImpl.class);
    worker.registerActivitiesImplementations(new BashActivitiesImpl());

    factory.start();

  }

}
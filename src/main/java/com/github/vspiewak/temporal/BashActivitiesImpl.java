package com.github.vspiewak.temporal;

import io.temporal.activity.Activity;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;

import java.io.BufferedReader;
import java.io.InputStreamReader;

@Slf4j
public class BashActivitiesImpl implements BashActivities {

  @Override
  @SneakyThrows
  public int execute(String cmd) {

    String workflowId = Activity.getExecutionContext().getInfo().getWorkflowId();
    String runId = Activity.getExecutionContext().getInfo().getRunId();

    MDC.put("workflowId", workflowId);

    ProcessBuilder processBuilder = new ProcessBuilder();
    processBuilder.command("bash", "-c", cmd);
    Process process = processBuilder.start();

    BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
    String line;
    while ((line = reader.readLine()) != null) {
      log.info("[{}] {}", runId, line);
    }

    process.waitFor();

    return process.exitValue();

  }

}

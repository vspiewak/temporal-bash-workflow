package com.github.vspiewak.temporal.activities;

import io.temporal.activity.Activity;
import io.temporal.spring.boot.ActivityImpl;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@ActivityImpl(taskQueues = "DefaultTaskQueue")
public class BashActivitiesImpl implements BashActivities {

  @Override
  @SneakyThrows
  public BashReturn execute(String cmd) {

    String workflowId = Activity.getExecutionContext().getInfo().getWorkflowId();
    String runId = Activity.getExecutionContext().getInfo().getRunId();

    MDC.put("workflowId", workflowId);

    ProcessBuilder processBuilder = new ProcessBuilder();
    processBuilder.command("bash", "-c", cmd);
    processBuilder.redirectErrorStream(true);
    Process process = processBuilder.start();

    BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
    String line;
    List<String> output = new ArrayList<>();
    while ((line = reader.readLine()) != null) {
      output.add(line);
      log.info("[{}] {}", runId, line);
    }

    process.waitFor();

    return new BashReturn(process.exitValue(), output);

  }

}

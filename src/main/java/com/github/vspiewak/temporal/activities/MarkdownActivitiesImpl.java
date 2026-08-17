package com.github.vspiewak.temporal.activities;

import com.github.vspiewak.temporal.workflows.CheckRepositoryResult;

import io.temporal.activity.Activity;
import io.temporal.spring.boot.ActivityImpl;
import lombok.SneakyThrows;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

@Component
@ActivityImpl(taskQueues = "DefaultTaskQueue")
public class MarkdownActivitiesImpl implements MarkdownActivities {

  @Override
  @SneakyThrows
  public String toMarkdown(String username, List<CheckRepositoryResult> results) {

    var md = new StringBuilder();

    md.append(String.format("# 🐙 %s — %d repositories%n%n", username, results.size()));
    md.append(String.format("| Repository | Default branch | Branches |%n"));
    md.append(String.format("|---|---|---|%n"));

    results.forEach(result -> {

      String defaultBranch;
      String branches;

      if (!result.ok()) {
        defaultBranch = "❌";
        branches = "❌";
      } else {
        defaultBranch = "main".equals(result.defaultBranch())
            ? "✅ main"
            : String.format("⚠️ %s", result.defaultBranch());
        branches = String.format("%d — %s", result.branches().size(), String.join(", ", result.branches()));
      }

      md.append(String.format("| %s | %s | %s |%n", result.repository(), defaultBranch, branches));

    });

    var runId = Activity.getExecutionContext().getInfo().getRunId();
    var file = Paths.get("reports", String.format("report_%s.md", runId));

    Files.createDirectories(file.getParent());
    Files.writeString(file, md.toString(), StandardCharsets.UTF_8);

    return file.toAbsolutePath().toString();

  }

}

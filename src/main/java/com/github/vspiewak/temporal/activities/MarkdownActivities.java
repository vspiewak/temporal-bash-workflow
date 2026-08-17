package com.github.vspiewak.temporal.activities;

import com.github.vspiewak.temporal.workflows.CheckRepositoryResult;

import io.temporal.activity.ActivityInterface;

import java.util.List;

@ActivityInterface
public interface MarkdownActivities {

  String toMarkdown(String username, List<CheckRepositoryResult> results);

}

package com.github.vspiewak.temporal.workflows;

import java.util.List;

public record CheckRepositoryResult(
    String repository,
    boolean ok,
    String defaultBranch,
    List<String> branches) {

  public static CheckRepositoryResult failed(String repository) {
    return new CheckRepositoryResult(repository, false, null, List.of());
  }

}

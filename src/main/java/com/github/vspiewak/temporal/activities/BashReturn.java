package com.github.vspiewak.temporal.activities;

import java.util.List;

public record BashReturn(
    int exitCode,
    List<String> output
) {
}

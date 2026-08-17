package com.github.vspiewak.temporal;

import java.util.List;

public record BashReturn(
    int exitCode,
    List<String> output
) {
}

package com.github.vspiewak.temporal.activities;

import io.temporal.activity.ActivityInterface;

@ActivityInterface
public interface BashActivities {

  BashReturn execute(String cmd);

}

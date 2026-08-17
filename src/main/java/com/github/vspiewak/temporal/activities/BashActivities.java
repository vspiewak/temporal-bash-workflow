package com.github.vspiewak.temporal;

import io.temporal.activity.ActivityInterface;

@ActivityInterface
public interface BashActivities {

  BashReturn execute(String cmd);

}

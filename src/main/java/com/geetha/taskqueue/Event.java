package com.geetha.taskqueue;
import java.time.Instant;
public record Event(Instant at,String type,String taskId,String detail) { }

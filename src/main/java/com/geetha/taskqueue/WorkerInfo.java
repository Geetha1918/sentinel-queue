package com.geetha.taskqueue;
import java.time.Instant;
public record WorkerInfo(String id,Instant lastSeen,String currentTaskId) { }

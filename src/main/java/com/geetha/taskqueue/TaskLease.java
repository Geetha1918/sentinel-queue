package com.geetha.taskqueue;
public record TaskLease(String taskId,String payload,String token,int attempt) { }

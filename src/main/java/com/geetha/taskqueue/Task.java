package com.geetha.taskqueue;
import java.time.Instant;
final class Task {
 final String id,payload; final int maxAttempts; final Instant createdAt; TaskState state=TaskState.QUEUED; int attempts; String workerId,token; Instant expiresAt,completedAt;
 Task(String id,String payload,int maxAttempts,Instant createdAt){this.id=id;this.payload=payload;this.maxAttempts=maxAttempts;this.createdAt=createdAt;}
 void claim(String worker,String lease,Instant expiry){state=TaskState.RUNNING;attempts++;workerId=worker;token=lease;expiresAt=expiry;}
 void release(){state=attempts>=maxAttempts?TaskState.FAILED:TaskState.QUEUED;workerId=null;token=null;expiresAt=null;}
 void complete(){state=TaskState.COMPLETED;completedAt=Instant.now();workerId=null;token=null;expiresAt=null;}
}

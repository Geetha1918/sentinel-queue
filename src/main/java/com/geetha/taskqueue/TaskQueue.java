package com.geetha.taskqueue;
import java.time.*; import java.util.*;
/** All state mutations are synchronized, so claim, heartbeat, completion, and reaping are atomic. */
public final class TaskQueue {
 private final Clock clock; private final Duration duration; private final Map<String,Task> tasks=new LinkedHashMap<>(); private final Map<String,WorkerInfo> workers=new HashMap<>(); private final Deque<Event> events=new ArrayDeque<>(); private long expirations;
 public TaskQueue(Clock c,Duration d){clock=c;duration=d;}
 public synchronized Task enqueue(String payload,int attempts){if(payload==null||payload.isBlank())throw new IllegalArgumentException("payload is required");if(attempts<1)throw new IllegalArgumentException("maxAttempts must be at least 1");Task t=new Task(UUID.randomUUID().toString(),payload,attempts,clock.instant());tasks.put(t.id,t);event("TASK_ENQUEUED",t.id,"maxAttempts="+attempts);return t;}
 public synchronized Optional<TaskLease> claim(String worker){if(worker==null||worker.isBlank())throw new IllegalArgumentException("workerId is required");Instant now=clock.instant();for(Task t:tasks.values())if(t.state==TaskState.QUEUED){String token=UUID.randomUUID().toString();t.claim(worker,token,now.plus(duration));touch(worker,t.id,now);event("TASK_CLAIMED",t.id,"worker="+worker+" attempt="+t.attempts);return Optional.of(new TaskLease(t.id,t.payload,token,t.attempts));}touch(worker,null,now);return Optional.empty();}
 public synchronized boolean heartbeat(String worker,String id,String token){Task t=tasks.get(id);if(!owns(t,worker,token))return false;t.expiresAt=clock.instant().plus(duration);touch(worker,id,clock.instant());return true;}
 public synchronized boolean complete(String worker,String id,String token){Task t=tasks.get(id);if(!owns(t,worker,token))return false;t.complete();touch(worker,null,clock.instant());event("TASK_COMPLETED",id,"worker="+worker);return true;}
 public synchronized int reapExpiredLeases(){int n=0;Instant now=clock.instant();for(Task t:tasks.values())if(t.state==TaskState.RUNNING&&!t.expiresAt.isAfter(now)){String worker=t.workerId;t.release();workers.remove(worker);expirations++;n++;event(t.state==TaskState.FAILED?"TASK_FAILED":"LEASE_EXPIRED",t.id,"worker="+worker);}return n;}
 public synchronized List<Task> tasks(){return new ArrayList<>(tasks.values());} public synchronized List<WorkerInfo> workers(){return workers.values().stream().sorted(Comparator.comparing(WorkerInfo::id)).toList();} public synchronized List<Event> events(){return new ArrayList<>(events);} public synchronized long expirations(){return expirations;}
 public synchronized long count(TaskState s){return tasks.values().stream().filter(t->t.state==s).count();}
 private boolean owns(Task t,String worker,String token){return worker!=null&&token!=null&&t!=null&&t.state==TaskState.RUNNING&&t.expiresAt.isAfter(clock.instant())&&worker.equals(t.workerId)&&token.equals(t.token);}
 private void touch(String id,String task,Instant now){workers.put(id,new WorkerInfo(id,now,task));} private void event(String type,String id,String detail){events.addFirst(new Event(clock.instant(),type,id,detail));while(events.size()>30)events.removeLast();}
}

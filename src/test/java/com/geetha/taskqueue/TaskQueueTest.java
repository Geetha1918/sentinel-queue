package com.geetha.taskqueue;
import java.time.*;
public final class TaskQueueTest {
 public static void main(String[] a){lifecycle();recovery();System.out.println("All TaskQueue tests passed");}
 static void lifecycle(){Clock c=Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"),ZoneOffset.UTC);TaskQueue q=new TaskQueue(c,Duration.ofSeconds(5));Task t=q.enqueue("consumer-lag-scan",2);TaskLease l=q.claim("worker-a").orElseThrow();ok(t.state==TaskState.RUNNING,"task claimed");ok(!q.complete("worker-b",t.id,l.token()),"non-owner rejected");ok(q.complete("worker-a",t.id,l.token()),"owner accepted");ok(!q.complete("worker-a",t.id,l.token()),"duplicate rejected");ok(t.state==TaskState.COMPLETED,"completed");}
 static void recovery(){MutableClock c=new MutableClock();TaskQueue q=new TaskQueue(c,Duration.ofSeconds(5));Task t=q.enqueue("connector-check",2);q.claim("failed");c.add(6);ok(q.reapExpiredLeases()==1,"expired lease found");ok(t.state==TaskState.QUEUED,"requeued");q.claim("replacement");c.add(6);q.reapExpiredLeases();ok(t.state==TaskState.FAILED,"retry budget enforced");ok(q.expirations()==2,"metric incremented");}
 static void ok(boolean v,String m){if(!v)throw new AssertionError(m);} static final class MutableClock extends Clock {Instant now=Instant.parse("2026-01-01T00:00:00Z");void add(long n){now=now.plusSeconds(n);}public ZoneId getZone(){return ZoneOffset.UTC;}public Clock withZone(ZoneId z){return this;}public Instant instant(){return now;}}
}

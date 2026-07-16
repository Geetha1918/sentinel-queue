package com.geetha.taskqueue;
import java.net.*; import java.net.http.*;
public final class HealthCheck { public static void main(String[] a)throws Exception{if(HttpClient.newHttpClient().send(HttpRequest.newBuilder(URI.create(a[0])).GET().build(),HttpResponse.BodyHandlers.discarding()).statusCode()!=200)System.exit(1);} }

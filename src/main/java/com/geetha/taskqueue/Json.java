package com.geetha.taskqueue;
import java.util.regex.*;
final class Json { private Json(){} static String string(String s,String k){Matcher m=Pattern.compile("\\\""+Pattern.quote(k)+"\\\"\\s*:\\s*\\\"([^\\\"]*)\\\"").matcher(s);return m.find()?m.group(1):null;} static int integer(String s,String k,int fallback){Matcher m=Pattern.compile("\\\""+Pattern.quote(k)+"\\\"\\s*:\\s*(\\d+)").matcher(s);return m.find()?Integer.parseInt(m.group(1)):fallback;} static String quote(String s){return "\""+s.replace("\\","\\\\").replace("\"","\\\"")+"\"";} }

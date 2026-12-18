package de.radblatt.ring;
import android.os.*;
import android.view.*;
import java.util.*;
import java.io.*;
import java.util.regex.*;
import java.lang.reflect.*;

public final class Bridge extends Binder {
 static final String TOKEN="de.radblatt.ring.control";
 private static native int openRing(int number,String unique);
 private static native int axis(int fd);
 private static native int next(int fd,int wait,long[] event);
 private static native int release(int fd);
 private volatile String state="Pausiert", selected="";
 private volatile boolean active;
 private volatile int[] mapping=Decoder.DEFAULTS;
 private volatile int generation,delay=320, count;
 private volatile long lastPress;
 private final Thread worker;
 public Bridge(){
  worker=new Thread(this::loop,"Radblatt");
  worker.setDaemon(true);worker.start();
 }
 @Override protected boolean onTransact(int code,Parcel data,Parcel reply,int flags)throws RemoteException{
  if(code==16777115){active=false;System.exit(0);return true;}
  if(code<1||code>4)return super.onTransact(code,data,reply,flags);
  data.enforceInterface(TOKEN);
  String result="";
  if(code==1){
   String id=data.readString();
   if(id==null||!id.matches("(?i)([a-f0-9]{2}:){5}[a-f0-9]{2}|"))throw new IllegalArgumentException();
   selected=id;delay=Math.max(0,Math.min(800,data.readInt()));
   int[] keys=new int[Decoder.DEFAULTS.length];
   for(int i=0;i<keys.length;i++)keys[i]=Decoder.checked(data.readInt());
   mapping=keys;
   active=true;generation++;worker.interrupt();
  } else if(code==2){active=false;generation++;worker.interrupt();}
  else if(code==4){try{result=String.join("\n",devices().values());}catch(Exception ignored){}}
  else result=(active?"1":"0")+"\n"+state+"\n"+count+"\n"+lastPress;
  reply.writeNoException();reply.writeString(result);return true;
 }
 static String dump(String service)throws Exception{
  java.lang.Process p=new ProcessBuilder("/system/bin/dumpsys","-t","2",service).redirectErrorStream(true).start();
  StringBuilder out=new StringBuilder();
  try(BufferedReader r=new BufferedReader(new InputStreamReader(p.getInputStream()))){
   String l;while((l=r.readLine())!=null){
    if(service.equals("window")){if(l.contains("mCurrentFocus="))out.append(l);}
    else if(l.contains("JX-11")||l.contains("Path:")||l.contains("UniqueId:")||l.trim().matches("\\d+: .*"))out.append(l.trim()).append('\n');
   }
  }finally{p.destroy();}
  return out.toString();
 }
 static Map<Integer,String> devices()throws Exception{
  Map<Integer,String> out=new TreeMap<>();boolean ring=false;int number=-1;
  for(String l:dump("input").split("\n")){
   if(l.matches("\\d+: .*")){ring=l.matches("\\d+: JX-11");number=-1;}
   else if(ring && l.matches("Path: /dev/input/event\\d+")){number=Integer.parseInt(l.substring(l.lastIndexOf("event")+5));out.put(number,"");}
   else if(ring && number>=0 && l.matches("(?i)UniqueId: ([a-f0-9]{2}:){5}[a-f0-9]{2}"))out.put(number,l.substring(10).toUpperCase(Locale.ROOT));
  }
  return out;
 }
 static boolean front()throws Exception{
  return Pattern.compile("com\\.zubersoft\\.mobilesheetspro/(?:com\\.zubersoft\\.mobilesheetspro)?\\.(?:MobileSheets|ui\\.activities\\.PedalActionActivity)\\b").matcher(dump("window")).find();
 }
 private Object manager;private Method inject;
 private boolean fallback;
 private void send(int key)throws Exception{
  if(!fallback){
   try{
    if(manager==null){
     Class<?> m;
     try{m=Class.forName("android.hardware.input.InputManagerGlobal");}
     catch(ClassNotFoundException e){m=Class.forName("android.hardware.input.InputManager");}
     manager=m.getMethod("getInstance").invoke(null);
     inject=m.getMethod("injectInputEvent",InputEvent.class,int.class);
    }
    long now=SystemClock.uptimeMillis();
    for(int action=0;action<2;action++){
     KeyEvent k=new KeyEvent(now,now,action,key,0,0,-1,0,0,InputDevice.SOURCE_KEYBOARD);
     if(!Boolean.TRUE.equals(inject.invoke(manager,k,0)))throw new IOException("Eingabe abgelehnt");
    }
    return;
   }catch(ReflectiveOperationException|SecurityException ex){fallback=true;}
  }
  java.lang.Process p=new ProcessBuilder("/system/bin/input","keyevent",Integer.toString(key)).start();
  if(p.waitFor()!=0)throw new IOException("Android blockiert Tasteneingabe");
 }
 private void loop(){
  try{System.loadLibrary("radblatt");}catch(Throwable e){state="Leser fehlt: "+e.getMessage();return;}
  while(true){
   int fd=-1;
   try{
    if(!active){state="Pausiert";Thread.sleep(15000);continue;}
    int g=generation;
    Map<Integer,String> list=devices();
    Integer n=null;
    for(Map.Entry<Integer,String> item:list.entrySet())if(selected.isEmpty()||selected.equalsIgnoreCase(item.getValue())){n=item.getKey();break;}
    if(n==null){state="Warte auf JX-11";Thread.sleep(2400);continue;}
    if(!front()){state="Bereit für MobileSheets";Thread.sleep(1200);continue;}
    if(g!=generation || !active)continue;
    fd=openRing(n,list.get(n));
    if(fd<0){state=fd==-16?"Ring belegt – alten Dienst stoppen":"Kein Zugriff auf Ring ("+fd+")";Thread.sleep(2500);continue;}
    Decoder d=new Decoder(axis(fd),delay,mapping);
    long[] e=new long[4];long focus=SystemClock.uptimeMillis();
    state="Ring aktiv";
    while(active && generation==g){
     int r=next(fd,300,e);if(r<0)break;
     int key=r==1?d.accept((int)e[0],(int)e[1],(int)e[2],e[3]):0;
     if(key!=0 || SystemClock.uptimeMillis()-focus>=800){
      if(!front())break;
      focus=SystemClock.uptimeMillis();
      if(key!=0 && active && g==generation && Math.abs(focus-e[3])<1500){send(key);count++;lastPress=SystemClock.elapsedRealtime();}
     }
    }
   }catch(InterruptedException ignored){}catch(Throwable e){
    state="Fehler: "+e.getClass().getSimpleName()+" "+e.getMessage();
    active=false;
   }finally{if(fd>=0)release(fd);}
  }
 }
}

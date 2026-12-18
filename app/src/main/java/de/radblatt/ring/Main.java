package de.radblatt.ring;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.util.concurrent.*;
import rikka.shizuku.Shizuku;

public class Main extends Activity {
 static final int PAPER=0xfff5f4ed,INK=0xff113c39,GREEN=0xff096854,MUTE=0xff486560;
 final Handler h=new Handler(Looper.getMainLooper());
 final ExecutorService queue=Executors.newSingleThreadExecutor();
 SharedPreferences prefs;TextView status,details;Button action,open,refresh;
 Switch separate;
 final Button[] swap=new Button[2],reset=new Button[2];
 boolean secondConfigured;
 Spinner rings,speed;
 final Spinner[] buttons=new Spinner[10];
 final String[] positions={"Links","Mitte","Rechts","Rad hoch","Rad runter"};
 void selectKey(int i,int key){
  for(int k=0;k<Decoder.OUTPUTS.length;k++)if(Decoder.OUTPUTS[k]==key){buttons[i].setSelection(k);return;}
 }
 String keyLabel(int key){
  switch(key){
   case 0:return "Aus";
   case 92:return "Bild hoch";
   case 93:return "Bild runter";
   case 21:return "Pfeil links";
   case 22:return "Pfeil rechts";
   case 19:return "Pfeil hoch";
   case 20:return "Pfeil runter";
   case 62:return "Leertaste";
   case 66:return "Enter";
   default:return "F"+(key-130);
  }
 }
 void setupButtons(LinearLayout page){
  text(page,"Rad und Tasten",21,24,INK,true);
  text(page,"Zum Ändern pausieren. Beim Starten wird die Belegung gespeichert. Funktionstasten wie F1 kannst du in MobileSheets zuweisen.",15,5,MUTE,false);
  separate=new Switch(this);
  separate.setText("Modi getrennt belegen");
  separate.setTextSize(17);separate.setTextColor(INK);separate.setMinHeight(dp(52));
  add(page,separate,10);
  TextView hint=text(page,"",15,0,MUTE,false);
  TextView title=text(page,"",18,16,GREEN,true);
  setupProfile(page,0);
  LinearLayout extra=box();add(page,extra,0);
  text(extra,"Modus 2 · Nach dem Umschalten",18,20,GREEN,true);
  setupProfile(extra,1);
  secondConfigured=prefs.contains("button5");
  separate.setChecked(prefs.getBoolean("separate",false));
  CompoundButton.OnCheckedChangeListener toggle=(v,on)->{
   if(on && !secondConfigured){
    for(int i=0;i<5;i++)buttons[i+5].setSelection(buttons[i].getSelectedItemPosition());
    secondConfigured=true;
   }
   title.setText(on?"Modus 1 · Startmodus":"Beide Modi");
   hint.setText(on?"Nach dem Umschalten zuerst das Rad oder eine Seitentaste benutzen. Die Mitte allein verrät den Modus nicht.":"Beide Modi nutzen die erste Belegung. Eine gespeicherte zweite Belegung bleibt erhalten.");
   extra.setVisibility(on?View.VISIBLE:View.GONE);
  };
  separate.setOnCheckedChangeListener(toggle);
  toggle.onCheckedChanged(separate,separate.isChecked());
 }
 void setupProfile(LinearLayout page,int profile){
  final int offset=profile*5;
  List<String> labels=new ArrayList<>();
  for(int key:Decoder.OUTPUTS)labels.add(keyLabel(key));
  for(int i:new int[]{3,4,0,1,2}){
   LinearLayout row=new LinearLayout(this);
   row.setGravity(Gravity.CENTER_VERTICAL);add(page,row,6);
   TextView label=text(row,positions[i],16,0,INK,true);
   label.setLayoutParams(new LinearLayout.LayoutParams(dp(112),-2));
   Spinner s=buttons[offset+i]=spinner(row);s.setPrompt(positions[i]);
   s.setContentDescription(positions[i]);choices(s,labels);
   selectKey(offset+i,prefs.getInt("button"+(offset+i),Decoder.initial(i,prefs.getBoolean("reverse",false))));
   if(i==4)swap[profile]=button(page,"Radbelegungen tauschen",6,false,v->{
    int up=buttons[offset+3].getSelectedItemPosition();
    buttons[offset+3].setSelection(buttons[offset+4].getSelectedItemPosition());buttons[offset+4].setSelection(up);
   });
  }
  reset[profile]=button(page,"Auf Standard zurücksetzen",10,false,v->{
   for(int i=0;i<5;i++)selectKey(offset+i,Decoder.DEFAULTS[i]);
   Toast.makeText(this,"Standard gewählt. Zum Speichern Steuerung starten.",Toast.LENGTH_SHORT).show();
  });
  text(page,"Setzt nur diese fünf Belegungen zurück. Ring und Mindestabstand bleiben erhalten.",14,5,MUTE,false);
 }
 final ArrayList<String> ids=new ArrayList<>();
 volatile IBinder service;boolean bound,active,visible,loading=true;
 Shizuku.UserServiceArgs spec;
 int dp(int n){return Math.round(getResources().getDisplayMetrics().density*n);}
 LinearLayout box(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
 void add(LinearLayout p,View v,int gap){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(gap);p.addView(v,lp);}
 GradientDrawable bg(int color,int r){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(r));return d;}
 TextView text(LinearLayout p,String s,int size,int gap,int color,boolean bold){
  TextView v=new TextView(this);v.setText(s);v.setTextColor(color);v.setTextSize(size);v.setLineSpacing(0,1.1f);
  if(bold)v.setTypeface(Typeface.create("sans-serif-medium",0));add(p,v,gap);return v;
 }
 Button button(LinearLayout p,String s,int gap,boolean primary,View.OnClickListener f){
  Button v=new Button(this);v.setAllCaps(false);v.setText(s);v.setTextSize(17);v.setTextColor(primary?Color.WHITE:GREEN);
  v.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x224DAE93),bg(primary?GREEN:0xffe1eee7,14),null));
  v.setMinHeight(dp(52));v.setElevation(0);v.setOnClickListener(f);add(p,v,gap);return v;
 }
 Spinner spinner(LinearLayout p){Spinner v=new Spinner(this,Spinner.MODE_DIALOG);v.setMinimumHeight(dp(52));add(p,v,2);return v;}
 void choices(Spinner s,List<String> data){ArrayAdapter<String> a=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,data);a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);s.setAdapter(a);}
 void launch(String pkg){
  Intent i=getPackageManager().getLaunchIntentForPackage(pkg);
  if(i==null)Toast.makeText(this,"App nicht gefunden. Bitte zuerst installieren.",Toast.LENGTH_LONG).show();else startActivity(i);
 }
 @Override public void onCreate(Bundle bundle){
  super.onCreate(bundle);prefs=getSharedPreferences("ring",0);
  getWindow().setStatusBarColor(PAPER);getWindow().setNavigationBarColor(PAPER);
  getWindow().getDecorView().setSystemUiVisibility( View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
  ScrollView sc=new ScrollView(this);sc.setBackgroundColor(PAPER);sc.setFitsSystemWindows(true);
  LinearLayout page=box();page.setPadding(dp(22),dp(26),dp(22),dp(30));
  sc.addView(page,new FrameLayout.LayoutParams(Math.min(getResources().getDisplayMetrics().widthPixels,dp(600)),-2,Gravity.CENTER_HORIZONTAL));setContentView(sc);
  text(page,"Radblatt",36,0,INK,true);text(page,"JX-11 für MobileSheets · beide Ringmodi",17,3,MUTE,false);
  LinearLayout card=box();card.setPadding(dp(20),dp(18),dp(20),dp(20));card.setBackground(bg(INK,22));add(page,card,22);
  status=text(card,"Verbindung prüfen …",23,0,Color.WHITE,true);details=text(card,"",15,7,0xffc7e9db,false);
  action=button(page,"Shizuku verbinden",14,true,v->clickMain());
  open=button(page,"MobileSheets öffnen",9,false,v->launch("com.zubersoft.mobilesheetspro"));
  text(page,"Ring",18,22,INK,true);rings=spinner(page);rings.setPrompt("JX-11 auswählen");setRings("");
  refresh=button(page,"Verbundene Ringe aktualisieren",3,false,v->scan());
  text(page,"Mindestabstand für gleiche Drehrichtung",16,18,INK,true);
  speed=spinner(page);choices(speed,Arrays.asList("150 ms","220 ms","320 ms","450 ms","600 ms"));speed.setSelection(prefs.getInt("speed",2));
  text(page,"Bei doppelten Seitenwechseln den Abstand erhöhen. Zum Ändern zuerst pausieren.",14,3,MUTE,false);
  setupButtons(page);
  text(page,"Radblatt sendet Befehle in der Hauptansicht und der Pedalbelegung von MobileSheets. In anderen erkannten MobileSheets-Ansichten wird der Ring blockiert. Nach einem Neustart Shizuku starten und Radblatt öffnen.",14,19,MUTE,false);
  spec=new Shizuku.UserServiceArgs(new ComponentName(this,Bridge.class)).processNameSuffix("wheel").version(8).daemon(true);
  Shizuku.addBinderReceivedListenerSticky(ready);Shizuku.addBinderDeadListener(dead);Shizuku.addRequestPermissionResultListener(permission);
 }
 void setRings(String found){
  String chosen=prefs.getString("id","");ids.clear();ids.add("");
  if(!chosen.isEmpty())ids.add(chosen);
  for(String x:found.split("\n"))if(!ids.contains(x)&&!x.isEmpty())ids.add(x);
  ArrayList<String> labels=new ArrayList<>(ids);labels.set(0,"Erster verbundener JX-11");
  for(int i=1;i<ids.size();i++)labels.set(i,"JX-11   ·   "+ids.get(i)+(found.contains(ids.get(i))?"":" (offline)"));
  choices(rings,labels);rings.setSelection(Math.max(0,ids.indexOf(chosen)));
 }
 final Shizuku.OnBinderReceivedListener ready=()->h.post(this::connect);
 final Shizuku.OnBinderDeadListener dead=()->h.post(()->{bound=false;service=null;connect();});
 final Shizuku.OnRequestPermissionResultListener permission=(code,result)->h.post(this::connect);
 final ServiceConnection connection=new ServiceConnection(){
  public void onServiceConnected(ComponentName n,IBinder b){service=b;bound=true;scan();read();}
  public void onServiceDisconnected(ComponentName n){service=null;bound=false;page("Dienst beendet","Erneut verbinden","Verbinden");}
 };
 void page(String title,String note,String label){
  status.setText(title);details.setText(note);action.setText(label);action.setEnabled(true);
  boolean edit=service!=null&&!active;rings.setEnabled(edit);refresh.setEnabled(edit);separate.setEnabled(edit);speed.setEnabled(edit);
  for(int i=0;i<2;i++){swap[i].setEnabled(edit);reset[i].setEnabled(edit);}
  for(Spinner s:buttons)s.setEnabled(edit);
 }
 boolean granted(){return Shizuku.pingBinder()&&Shizuku.checkSelfPermission()==PackageManager.PERMISSION_GRANTED;}
 void connect(){
  if(isDestroyed())return;
  if(!Shizuku.pingBinder()){page("Shizuku starten","Shizuku installieren und über ADB oder WLAN-Debugging starten.","Shizuku öffnen");return;}
  if(!granted()){page("Freigabe erforderlich","Radblatt braucht über Shizuku Shell-Rechte für den Ring und die Blättertasten.","Zugriff erlauben");return;}
  if(service!=null){read();return;}
  if(!bound){
   page("Verbinden …","Der Eingabedienst wird gestartet.","Erneut verbinden");
   try{bound=true;Shizuku.bindUserService(spec,connection);}
   catch(Exception e){bound=false;error(e);}
   h.postDelayed(()->{if(service==null&&!isDestroyed()){bound=false;page("Dienst nicht erreichbar","Bitte Shizuku prüfen.","Erneut verbinden");}},6500);
  }
 }
 void clickMain(){
  if(!Shizuku.pingBinder()){launch("moe.shizuku.privileged.api");return;}
  if(!granted()){Shizuku.requestPermission(11);return;}
  if(service==null){connect();return;}
  if(!active){
   SharedPreferences.Editor edit=prefs.edit().putString("id",ids.get(rings.getSelectedItemPosition())).remove("reverse").putInt("speed",speed.getSelectedItemPosition());
   edit.putBoolean("separate",separate.isChecked());
   for(int i=0;i<(secondConfigured?10:5);i++)edit.putInt("button"+i,Decoder.OUTPUTS[buttons[i].getSelectedItemPosition()]);
   edit.apply();
  }
  final int cmd=active?2:1;action.setEnabled(false);
  queue.execute(()->{try{call(cmd);h.postDelayed(this::read,350);}catch(Exception e){error(e);}});
 }
 String call(int code)throws Exception{
  Parcel d=Parcel.obtain(),r=Parcel.obtain();
  try{
   d.writeInterfaceToken(Bridge.TOKEN);
   if(code==1){d.writeString(prefs.getString("id",""));d.writeInt(new int[]{150,220,320,450,600}[prefs.getInt("speed",2)]);}
   if(code==1){
    boolean split=prefs.getBoolean("separate",false);
    d.writeInt(split?1:0);
    for(int i=0;i<(split?10:5);i++)d.writeInt(prefs.getInt("button"+i,Decoder.DEFAULTS[i%5]));
   }
   IBinder b=service;if(b==null||!b.transact(code,d,r,0))throw new RemoteException();
   r.readException();return r.readString();
  }finally{d.recycle();r.recycle();}
 }
 void error(Exception e){h.post(()->page("Verbindung prüfen",e.toString(),"Erneut versuchen"));}
 void scan(){queue.execute(()->{try{String s=call(4);h.post(()->setRings(s));}catch(Exception e){error(e);}});}
 void read(){
  if(service==null)return;
  queue.execute(()->{try{String[] a=call(3).split("\n");h.post(()->{
   active=a[0].equals("1");String info=active?"Befehle seit Dienststart: "+a[2]:"Ring auswählen und Steuerung starten.";
   page(a[1],info,active?"Steuerung pausieren":"Steuerung starten");
  });}catch(Exception e){error(e);}});
 }
 final Runnable tick=new Runnable(){public void run(){if(visible){read();h.postDelayed(this,1500);}}};
 @Override protected void onResume(){super.onResume();visible=true;connect();h.postDelayed(tick,1500);}
 @Override protected void onPause(){visible=false;h.removeCallbacks(tick);super.onPause();}
 @Override protected void onDestroy(){
  Shizuku.removeBinderReceivedListener(ready);Shizuku.removeBinderDeadListener(dead);Shizuku.removeRequestPermissionResultListener(permission);
  if(bound&&Shizuku.pingBinder())try{Shizuku.unbindUserService(spec,connection,false);}catch(Exception ignored){}
  h.removeCallbacksAndMessages(null);queue.shutdown();super.onDestroy();
 }
}

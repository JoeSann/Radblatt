package de.radblatt.ring;
import java.util.regex.Pattern;

final class RingFocus {
 static final int OUTSIDE=0, BLOCK=1, CONTROL=2;
 private static final String PKG="com\\.zubersoft\\.mobilesheetspro";
 private static final String PREFIX="(?:^|\\s)"+PKG+"/";
 private static final Pattern APP=Pattern.compile(PREFIX);
 private static final Pattern ACTIVE=Pattern.compile(PREFIX+"(?:"+PKG+")?\\.(?:MobileSheets|ui\\.activities\\.PedalActionActivity)(?=\\s|\\}|$)");
 static int classify(String focus){
  if(ACTIVE.matcher(focus).find())return CONTROL;
  return APP.matcher(focus).find()?BLOCK:OUTSIDE;
 }
}

final class Decoder {
 static final int[] OUTPUTS={0,92,93,131,132,133,134,135,136,137,138,139,140,141,142,21,22,19,20,62,66};
 static final int[] DEFAULTS={92,0,93,92,93};
 static int initial(int slot,boolean reversed){
  return DEFAULTS[reversed && slot>=3?7-slot:slot];
 }
 static int checked(int key){
  for(int allowed:OUTPUTS)if(key==allowed)return key;
  throw new IllegalArgumentException("Unzulässige Tastenbelegung");
 }
 private final int[] buttons;
 private boolean second;
 boolean secondMode(){return second;}
 private int action(int slot){
  return buttons[slot+(second && buttons.length==10?5:0)];
 }
 private boolean touching;
 private boolean multiTouch,firstY;
 private int x=-1;
 void attach(boolean mt,int currentX,boolean down){
  multiTouch=mt;x=currentX;
  touching=down;
  path=-2; // Ignore an incomplete swipe when taking over the ring.
  if(mt && down && x==495)second=true;
 }
 // Only match complete JX-11 swipes between BTN_TOUCH down and up.
 // The first and reset coordinates can arrive outside that interval.
 private static final int[][] PATHS={
  {340,380,420,800}, {660,620,580,200},
  {380,410,440,470,530,1000}, {590,560,530,470,0}
 };
 private int path=-1,step,pending;
 private long began,pendingAt,horizontalUntil=-1;
 private void sample(int axis,int value){
  if(path==-2)return;
  if(path==-1){
   for(int i=0;i<PATHS.length;i++){
    if(axis==(i<2?0:1) && value==PATHS[i][0]){
     path=i;step=1;return;
    }
   }
   return;
  }
  if(axis!=(path<2?0:1))return;
  // Some Android multitouch drivers preserve the out-of-range final Y.
  if(path==2 && step==5 && value==1200)value=1000;
  if(step>=PATHS[path].length || PATHS[path][step]!=value)path=-2;
  else step++;
 }
 private int finish(long ms){
  if(path<0 || step!=PATHS[path].length || ms<began || ms-began>450)return 0;
  if(path<2){second=false;return action(path==0?0:2);}
  return wheel(path==2?3:4,began,false);
 }
 int waitMillis(){return pending==0?300:15;}
 int flush(){
  int candidate=pending;pending=0;
  return candidate==0?0:wheel(candidate,pendingAt,true);
 }
 int y,prev; long last; final int delay;
 Decoder(int y,int delay,int[] mapping){
  this(y,delay,mapping,false);
 }
 Decoder(int y,int delay,int[] mapping,boolean previousMode){
  second=previousMode;
  this.y=y;this.delay=delay;
  if(mapping.length!=5 && mapping.length!=10)throw new IllegalArgumentException();
  buttons=mapping.clone();
  for(int key:buttons)checked(key);
 }
 int accept(int type,int code,int val,long ms){
  if(type==1 && code==330){
   pending=0;
   if(val==1){touching=true;firstY=true;began=ms;path=-1;step=0;return 0;}
   if(val!=0 || !touching)return 0;
   touching=false;
   return finish(ms);
  }
  int direction;
  if(type==3 && code==0){
   x=val;
   if(touching)sample(0,val);
   else if(val==300 || val==700)horizontalUntil=ms+120;
   return 0;
  }
  if(type==3 && code==1){
   int d=val-y; y=val;
   if(touching){
    // On split HID devices the direct wheel holds one contact at X=495.
    // The swipe wheel reports X=500 and ends the contact after each tick.
    if(!multiTouch || x!=495){sample(1,val);return 0;}
    if(firstY && (val==520 || val==470))d=val-500;
    firstY=false;
    if(d==20 || d==-30)return wheel(d==20?3:4,ms,true);
    return 0;
   }
   if(ms<=horizontalUntil && (val==500 || val==505))return 0;
   if(d==20)direction=3; else if(d==-30)direction=4; else return 0;
   // At these two positions a real wheel tick can also be the
   // preamble to a swipe. Wait briefly for the contact report.
   if(val==350 || val==620){pending=direction;pendingAt=ms;return 0;}
   pending=0;
  } else if(type==1 && val==1){
   // Linux EV_KEY down only. Wheel timing must never swallow a button press.
   switch(code){
    case 418: second=true;return action(0);
    case 419: second=true;return action(2);
    case 165: return action(0);
    case 114: case 115: case 164: return action(1);
    case 163: return action(2);
    default: return 0;
   }
  }else return 0;
  return wheel(direction,ms,true);
 }
 private int wheel(int direction,long ms,boolean direct){
  if(second!=direct && buttons.length==10)prev=0;
  second=direct;
  if(prev==direction && ms-last<delay && ms>=last)return 0;
  last=ms; prev=direction; return action(direction);
 }
}

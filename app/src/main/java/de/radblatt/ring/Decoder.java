package de.radblatt.ring;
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
 int y,prev; long last; final int delay;
 Decoder(int y,int delay,int[] mapping){
  this.y=y;this.delay=delay;
  if(mapping.length!=DEFAULTS.length)throw new IllegalArgumentException();
  buttons=mapping.clone();
  for(int key:buttons)checked(key);
 }
 int accept(int type,int code,int val,long ms){
  int direction;
  if(type==3 && code==1){
   int d=val-y; y=val;
   if(d==20)direction=3; else if(d==-30)direction=4; else return 0;
  } else if(type==1 && val==1){
   // Linux EV_KEY down only. Wheel timing must never swallow a button press.
   switch(code){
    case 165: case 418: return buttons[0];
    case 114: case 115: case 164: return buttons[1];
    case 163: case 419: return buttons[2];
    default: return 0;
   }
  }else return 0;
  if(prev==direction && ms-last<delay && ms>=last)return 0;
  last=ms; prev=direction; return buttons[direction];
 }
}

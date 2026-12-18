package de.radblatt.ring;
final class Decoder {
 int y,prev; long last; final int delay; final boolean reverse;
 Decoder(int y,int delay,boolean reverse){this.y=y;this.delay=delay;this.reverse=reverse;}
 int accept(int type,int code,int val,long ms){
  int key;
  if(type==3 && code==1){
   int d=val-y; y=val;
   if(d==20)key=92; else if(d==-30)key=93; else return 0;
   if(reverse)key=185-key;
  } else if(type==1 && val==1){
   if(code==165||code==418)key=92;
   else if(code==163||code==419)key=93;
   else return 0;
  }else return 0;
  if(prev==key && ms-last<delay && ms>=last)return 0;
  last=ms; prev=key; return key;
 }
}

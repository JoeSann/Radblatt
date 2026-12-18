package de.radblatt.ring;
public final class DecoderTest {
 static void check(int expected,int actual){if(expected!=actual)throw new AssertionError(expected+" != "+actual);}
 public static void main(String[] args){
  Decoder d=new Decoder(470,320,false);
  check(93,d.accept(3,1,440,1000));
  check(0,d.accept(3,1,410,1040));
  check(92,d.accept(3,1,430,1100));
  check(0,d.accept(3,1,450,1110));
  check(92,d.accept(3,1,470,1420));
  check(0,d.accept(3,1,0,1800));
  check(0,d.accept(3,1,470,1900));
  check(93,d.accept(3,1,440,2000));
  check(92,d.accept(1,165,1,3000));
  check(0,d.accept(1,165,0,3100));
  check(93,d.accept(1,163,1,4000));
  check(0,d.accept(3,0,400,5100));
  d=new Decoder(470,320,true);
  check(92,d.accept(3,1,440,5200));
  check(93,d.accept(3,1,460,5400));
  System.out.println("14 decoder checks passed");
 }
}

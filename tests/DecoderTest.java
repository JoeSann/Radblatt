package de.radblatt.ring;
public final class DecoderTest {
 static void check(int expected,int actual){if(expected!=actual)throw new AssertionError(expected+" != "+actual);}
 public static void main(String[] args){
  Decoder d=new Decoder(470,320,Decoder.DEFAULTS);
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
  d=new Decoder(470,320,new int[]{92,0,93,93,92});
  check(92,d.accept(3,1,440,5200));
  check(93,d.accept(3,1,460,5400));
  check(0,d.accept(1,114,1,5500));
  check(92,d.accept(1,418,1,5510));
  check(93,d.accept(1,419,1,5520));
  d=new Decoder(470,600,new int[]{131,132,133,92,93});
  check(92,d.accept(3,1,490,6000));
  check(131,d.accept(1,418,1,6010));
  check(132,d.accept(1,114,1,6020));
  check(133,d.accept(1,419,1,6030));
  check(0,d.accept(3,1,510,6040));
  check(131,d.accept(1,165,1,6050));
  check(133,d.accept(1,163,1,6060));
  check(132,d.accept(1,115,1,6070));
  check(132,d.accept(1,164,1,6080));
  check(0,d.accept(1,114,2,6090));
  check(0,d.accept(1,114,0,6100));
  check(0,d.accept(1,30,1,6110));
  d=new Decoder(470,320,new int[]{0,92,0,93,92});
  check(0,d.accept(1,165,1,6200));
  check(0,d.accept(1,163,1,6210));
  check(92,d.accept(1,114,1,6220));
  check(92,d.accept(3,1,440,6230));
  try{Decoder.checked(26);throw new AssertionError("Unexpected power key");}
  catch(IllegalArgumentException expected){}
  check(93,Decoder.initial(3,true));
  check(92,Decoder.initial(4,true));
  check(0,Decoder.initial(1,true));
  check(92,Decoder.initial(3,false));
  check(93,Decoder.initial(4,false));
  d=new Decoder(470,320,new int[]{0,0,0,134,135});
  check(134,d.accept(3,1,490,7000));
  check(0,d.accept(3,1,510,7100));
  check(135,d.accept(3,1,480,7200));
  d=new Decoder(470,320,new int[]{0,0,0,0,66});
  check(0,d.accept(3,1,490,7300));
  check(66,d.accept(3,1,460,7400));
  d=new Decoder(470,320,new int[]{0,0,0,62,62});
  check(62,d.accept(3,1,490,7500));
  check(62,d.accept(3,1,460,7600));
  System.out.println("46 decoder checks passed");
 }
}

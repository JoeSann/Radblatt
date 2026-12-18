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
  String pkg="com.zubersoft.mobilesheetspro";
  String focus="  mCurrentFocus=Window{abc u0 "+pkg+"/";
  check(RingFocus.CONTROL,RingFocus.classify(focus+pkg+".MobileSheets}"));
  check(RingFocus.CONTROL,RingFocus.classify(focus+".ui.activities.PedalActionActivity}"));
  check(RingFocus.BLOCK,RingFocus.classify(focus+".MobileSheetsOther}"));
  check(RingFocus.BLOCK,RingFocus.classify(focus+".Settings}"));
  check(RingFocus.OUTSIDE,RingFocus.classify("mCurrentFocus=null"));
  check(RingFocus.OUTSIDE,RingFocus.classify(" u0 other."+pkg+"/.MobileSheets}"));
  check(RingFocus.OUTSIDE,RingFocus.classify(" u0 com.android.settings/.Settings}"));
  d=new Decoder(450,320,Decoder.DEFAULTS);
  check(0,d.accept(1,330,1,8000));
  check(0,d.accept(1,320,1,8000));
  check(0,d.accept(1,257,1,8000));
  check(0,d.accept(3,40,1,8000));
  check(0,d.accept(3,0,495,8000));
  check(0,d.accept(3,1,470,8000));
  check(0,d.accept(3,1,440,8047));
  check(0,d.accept(1,330,0,8100));
  check(92,d.accept(3,1,460,8120));
  d=new Decoder(600,320,Decoder.DEFAULTS);
  check(0,d.accept(3,1,620,9000));
  check(92,d.flush());
  check(0,d.flush());
  d=new Decoder(600,320,Decoder.DEFAULTS);
  check(0,d.accept(3,1,620,9000));
  check(0,d.accept(1,330,1,9001));
  check(0,d.flush());
  check(0,d.accept(3,1,590,9002));
  check(0,d.accept(1,330,0,9022));
  d=new Decoder(530,320,Decoder.DEFAULTS);
  check(0,d.accept(3,0,300,9200));
  check(0,d.accept(3,1,500,9200));
  replay();
  honor(320,true);
  honor(450,false);
  int[] split={131,132,133,134,135,136,137,138,139,140};
  d=new Decoder(500,320,split);
  check(132,d.accept(1,114,1,10000));
  check(139,d.accept(3,1,520,10100));
  check(137,d.accept(1,115,1,10110));
  check(136,d.accept(1,418,1,10120));
  check(138,d.accept(1,419,1,10130));
  check(140,d.accept(3,1,490,10140));
  d=new Decoder(500,320,split,d.secondMode());
  check(137,d.accept(1,114,1,10200));
  check(140,d.accept(3,1,470,10210));
  check(0,d.accept(1,330,1,10220));
  for(int y:new int[]{590,560,530,470,0})check(0,d.accept(3,1,y,10230));
  check(135,d.accept(1,330,0,10270));
  check(132,d.accept(1,115,1,10280));
  check(0,d.accept(1,330,1,10300));
  for(int x:new int[]{340,380,420,800})check(0,d.accept(3,0,x,10330));
  check(131,d.accept(1,330,0,10460));
  check(138,d.accept(1,419,1,10490));
  check(137,d.accept(1,114,1,10500));
  System.out.println("Decoder checks, mode switching and 180-event JX-11 replay passed");
 }
 static void honor(int delay,boolean extraTick){
  Decoder decoder=new Decoder(170,delay,new int[]{131,132,133,134,135,136,137,138,139,140});
  decoder.attach(true,495,true);
  int[][] events={
   {0,3,1,190},
   {2,3,1,210},
   {696,3,1,230},
   {1455,3,1,200},
   {1456,3,1,170},
   {2143,3,1,140},
   {2186,3,1,110},
   {4297,1,418,1},
   {4300,1,418,0},
   {5453,1,114,1},
   {5454,1,114,0},
   {6719,1,419,1},
   {6720,1,419,0},
   {10110,1,330,0},
   {12195,1,330,1},
   {12195,3,0,500},
   {12195,3,1,350},
   {12205,3,1,380},
   {12212,3,1,410},
   {12220,3,1,440},
   {12227,3,1,470},
   {12243,3,1,530},
   {12250,3,1,1200},
   {12257,1,330,0},
   {13614,1,330,1},
   {13614,3,1,350},
   {13615,3,1,380},
   {13622,3,1,410},
   {13630,3,1,440},
   {13653,3,1,470},
   {13654,3,1,530},
   {13660,3,1,1200},
   {13682,1,330,0},
   {15018,1,330,1},
   {15018,3,1,620},
   {15025,3,1,590},
   {15032,3,1,560},
   {15047,3,1,530},
   {15055,3,1,470},
   {15062,3,1,0},
   {15078,1,330,0},
   {16665,1,330,1},
   {16665,3,1,620},
   {16667,3,1,590},
   {16682,3,1,560},
   {16690,3,1,530},
   {16698,3,1,470},
   {16713,3,1,0},
   {16720,1,330,0},
   {18806,1,330,1},
   {18806,3,0,300},
   {18806,3,1,505},
   {18835,3,0,340},
   {18835,3,1,500},
   {18866,3,0,380},
   {18866,3,1,505},
   {18895,3,0,420},
   {18895,3,1,500},
   {18926,3,0,800},
   {18926,3,1,505},
   {18956,1,330,0},
   {20810,1,115,1},
   {20811,1,115,0},
   {22304,1,330,1},
   {22304,3,0,700},
   {22330,3,0,660},
   {22330,3,1,500},
   {22362,3,0,620},
   {22362,3,1,505},
   {22394,3,0,580},
   {22394,3,1,500},
   {22424,3,0,200},
   {22424,3,1,505},
   {22452,1,330,0},
   {58456,1,330,1},
   {58456,3,0,495},
   {58456,3,1,520},
   {58466,3,1,540},
   {60684,3,1,510},
   {61073,3,1,480},
  };
  java.util.List<Integer> got=new java.util.ArrayList<>();
  for(int[] e:events){
   int key=decoder.accept(e[1],e[2],e[3],e[0]);
   if(key!=0)got.add(key);
  }
  java.util.List<Integer> expected=new java.util.ArrayList<>(java.util.Arrays.asList(
    139,139,140,140,136,137,138,134,134,135,135,131,132,133,139,140));
  if(extraTick)expected.add(140);
  if(!got.equals(expected))throw new AssertionError("Honor: "+got);
 }
 static void replay(){
  // Milliseconds since first event, type, code, value. No device IDs.
  int[][] events={
   {0,1,115,1},
   {0,1,115,0},
   {2677,3,0,700},
   {2738,1,320,1},
   {2739,1,330,1},
   {2739,1,257,1},
   {2739,3,1,505},
   {2790,3,0,660},
   {2790,3,1,500},
   {2800,3,0,620},
   {2800,3,1,505},
   {2823,3,0,580},
   {2823,3,1,500},
   {2857,3,0,200},
   {2857,3,1,505},
   {2914,1,330,0},
   {2914,1,257,0},
   {2914,3,1,500},
   {2914,1,320,0},
   {2914,3,0,100},
   {4859,3,0,500},
   {4859,3,1,620},
   {4859,1,330,1},
   {4859,1,320,1},
   {4859,1,257,1},
   {4860,3,1,590},
   {4861,3,1,560},
   {4871,3,1,530},
   {4882,3,1,470},
   {4894,3,1,0},
   {4904,1,330,0},
   {4904,1,257,0},
   {4904,3,1,470},
   {4916,1,320,0},
   {5692,3,1,620},
   {5692,1,330,1},
   {5692,1,320,1},
   {5692,1,257,1},
   {5703,3,1,590},
   {5715,3,1,560},
   {5736,3,1,530},
   {5737,3,1,470},
   {5749,3,1,0},
   {5760,1,330,0},
   {5760,1,257,0},
   {5760,3,1,470},
   {5771,1,320,0},
   {6489,3,1,620},
   {6490,1,330,1},
   {6490,1,320,1},
   {6490,1,257,1},
   {6491,3,1,590},
   {6491,3,1,560},
   {6502,3,1,530},
   {6502,3,1,470},
   {6513,3,1,0},
   {6524,1,330,0},
   {6524,1,257,0},
   {6524,3,1,470},
   {6535,1,320,0},
   {46893,3,1,350},
   {46893,1,330,1},
   {46893,1,320,1},
   {46893,1,257,1},
   {46894,3,1,380},
   {46894,3,1,410},
   {46901,3,1,440},
   {46913,3,1,470},
   {46923,3,1,530},
   {46934,3,1,1000},
   {46945,1,330,0},
   {46945,1,320,0},
   {46945,1,257,0},
   {46945,3,1,530},
   {48262,3,1,620},
   {48262,1,330,1},
   {48262,1,320,1},
   {48262,1,257,1},
   {48263,3,1,590},
   {48263,3,1,560},
   {48263,3,1,530},
   {48274,3,1,470},
   {48297,3,1,0},
   {48297,1,330,0},
   {48297,1,257,0},
   {48297,3,1,470},
   {48307,1,320,0},
   {52560,3,0,300},
   {52560,3,1,500},
   {52582,1,320,1},
   {52616,1,330,1},
   {52616,1,257,1},
   {52616,3,1,505},
   {52640,3,0,340},
   {52640,3,1,500},
   {52673,3,0,380},
   {52673,3,1,505},
   {52706,3,0,420},
   {52706,3,1,500},
   {52728,3,0,800},
   {52728,3,1,505},
   {52763,1,330,0},
   {52763,1,257,0},
   {52763,3,1,500},
   {52796,1,320,0},
   {52796,3,0,900},
   {54235,1,114,1},
   {54235,1,114,0},
   {55508,3,0,700},
   {55508,1,320,1},
   {55519,1,330,1},
   {55519,1,257,1},
   {55519,3,1,505},
   {55553,3,0,660},
   {55553,3,1,500},
   {55586,3,0,620},
   {55586,3,1,505},
   {55609,3,0,580},
   {55609,3,1,500},
   {55642,3,0,200},
   {55642,3,1,505},
   {55678,1,330,0},
   {55678,1,257,0},
   {55678,3,1,500},
   {55699,1,320,0},
   {55699,3,0,100},
   {57216,3,0,500},
   {57216,3,1,350},
   {57216,1,330,1},
   {57216,1,320,1},
   {57216,1,257,1},
   {57216,3,1,380},
   {57218,3,1,410},
   {57229,3,1,440},
   {57239,3,1,470},
   {57251,3,1,530},
   {57262,3,1,1000},
   {57274,1,330,0},
   {57274,1,320,0},
   {57274,1,257,0},
   {57274,3,1,530},
   {58354,3,1,620},
   {58354,1,330,1},
   {58354,1,320,1},
   {58354,1,257,1},
   {58354,3,1,590},
   {58365,3,1,560},
   {58376,3,1,530},
   {58387,3,1,470},
   {58399,3,1,0},
   {58399,1,330,0},
   {58399,1,257,0},
   {58399,3,1,470},
   {58410,1,320,0},
   {59549,3,1,620},
   {59549,1,330,1},
   {59549,1,320,1},
   {59549,1,257,1},
   {59549,3,1,590},
   {59550,3,1,560},
   {59558,3,1,530},
   {59568,3,1,470},
   {59580,3,1,0},
   {59592,1,330,0},
   {59592,1,257,0},
   {59592,3,1,470},
   {59603,1,320,0},
   {60152,3,1,620},
   {60152,1,330,1},
   {60152,1,320,1},
   {60152,1,257,1},
   {60152,3,1,590},
   {60153,3,1,560},
   {60165,3,1,530},
   {60177,3,1,470},
   {60188,3,1,0},
   {60199,1,330,0},
   {60199,1,257,0},
   {60199,3,1,470},
   {60210,1,320,0},
  };
  Decoder decoder=new Decoder(500,320,new int[]{131,132,133,134,135,136,137,138,139,140});
  java.util.List<Integer> got=new java.util.ArrayList<>();
  long last=0;
  for(int[] e:events){
   if(e[0]-last>=15){
    int pending=decoder.flush();
    if(pending!=0)got.add(pending);
   }
   int key=decoder.accept(e[1],e[2],e[3],e[0]);
   if(key!=0)got.add(key);
   last=e[0];
  }
  check(180,events.length);
  check(0,decoder.flush());
  if(!got.equals(java.util.Arrays.asList(132,133,135,135,135,134,135,131,132,133,134,135,135,135)))
   throw new AssertionError("Unexpected actions: "+got);
 }
}

package goetyrelics;
class CheckHealth {
 public static void main(String[] args){
  assert ArmyHealth.scale(20,20,24)==24;
  assert ArmyHealth.scale(10,20,24)==12;
  assert ArmyHealth.scale(0,20,24)==0;
  assert ArmyHealth.scale(24,24,20)==20;
  assert ArmyHealth.scale(19,24,24)==19;
  assert ArmyHealth.scale(35,35,40)==40;
  float largest=0;
  for(int i=1;i<=240;i++){
   float original=i/10f,hp=original;
   for(int n=0;n<1000;n++)hp=ArmyHealth.scale(ArmyHealth.scale(hp,24,20),20,24);
   largest=Math.max(largest,Math.abs(hp-original));
  }
  assert largest<0.00001f;
  System.out.println("PASS max drift after 1000 cycles: "+largest);
 }
}

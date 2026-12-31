package goetyrelics;

public class CheckDrape {
 static AstralDrape run(int frames) {
  var cloth=new AstralDrape();
  for(int n=0;n<=frames*65;n++) {
   double t=(double)n/frames;
   float move=t>10&&t<=32?.35f:0;
   cloth.advance(t,move,0,move*2,move*2,-move*2,false);
   for(var chain:cloth.cloth) {
    for(int i=1;i<=8;i++){
     double len=Math.sqrt(Math.pow(chain.x[i]-chain.x[i-1],2)+Math.pow(chain.y[i]-chain.y[i-1],2)+Math.pow(chain.z[i]-chain.z[i-1],2));
     assert Math.abs(len-chain.length)<.0001;
     assert chain.y[i]>chain.y[i-1];
    }
   }
   if(t==32) assert cloth.cloth[4].z[8]>cloth.cloth[3].z[8];
   if(t==33) assert cloth.cloth[1].z[8]>5;
  }
  return cloth;
 }
 static float motion(float speed) {
  var d=new AstralDrape();
  float min=99,max=0,back=0,prev=0;
  for(int i=0;i<=600;i++) {
   float leg=Math.min(1,speed*4)*(float)Math.sin(i*.095);
   d.advance(i/6.,speed,0,0,leg,-leg,false);
   float hem=d.cloth[3].z[8];
   assert Math.abs(d.rightPitch+d.leftPitch)<.001f;
   assert d.rightPitch*leg>=0 && d.leftPitch*leg<=0;
   if(i>300) {
    min=Math.min(min,hem);max=Math.max(max,hem);
    assert Math.abs(hem-prev)<.12f;
    back+=d.cloth[1].z[8]/300;
   }
   prev=hem;
  }
  assert max-min<(speed<.1f?.25f:1);
  return back;
 }
 public static void main(String[] args) {
  for(float speed:new float[]{.215f,.28f,.45f}) {
   AstralDrape drape=new AstralDrape();
   var cape=drape.cloth[1];
   for(int step=-360;step<=180;step++){
    float z=cape.z[8],y=cape.y[8];
    drape.advance((step+360)/6.,step<=0?speed:0,0,0,0,0,false);
    if(step>0)assert Math.hypot(cape.z[8]-z,cape.y[8]-y)<.55;
    if(step==36)assert cape.z[8]>10;
   }
   assert cape.z[8]<4.5;
  }
  float still=motion(0),slow=motion(.04f),walk=motion(.215f),run=motion(.28f);
  assert still<slow && slow<walk && walk>12 && run>walk+2;

  var a=run(2);var b=run(12);
  for(int i=0;i<=8;i++)assert Math.abs(a.cloth[1].z[i]-b.cloth[1].z[i])<.002;
  for(int t=66;t<=102;t++) b.advance(t,4,6,0,0,0,true);
  assert b.cloth[1].z[8]>13;
  b.advance(109,0,0,0,0,0,false);
  assert b.cloth[1].z[8]<3;
  System.out.println("Drape: pinned lengths, asymmetric stride, stop, 40/240 FPS, fast flight and recovery passed");
 }
}


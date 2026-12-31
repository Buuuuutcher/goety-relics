package goetyrelics;

/** Five hanging strips in a gravity-aligned frame. One tick is six solver steps. */
final class AstralDrape {
 static final int N=16, LINKS=8;
 static final class Chain {
  final float[] x=new float[9],y=new float[9],z=new float[9];
  final float[] px=new float[9],py=new float[9],pz=new float[9];
  final float[] oldX=new float[9],oldY=new float[9],oldZ=new float[9];
  final float length,side;
  final boolean front;
  Chain(float length,float side,boolean front) {
   this.length=length/LINKS;
   this.side=side;
   this.front=front;
   reset();
  }
  private float gait;
  void reset() {
   gait=0;
   for(int i=0;i<=LINKS;i++) {
    x[i]=px[i]=oldX[i]=0;
    y[i]=py[i]=oldY[i]=length*i*.995f;
    z[i]=pz[i]=oldZ[i]=length*i*.099875f;
   }
  }
  void step(float drag,float cross,float down,float stride,float gust) {
   // Filter each leg independently. Never project a raw walk angle onto every link.
   gait+=(Math.min(stride,1.55f)-gait)*.085f;
   float damping=front?.78f:.902f;
   for(int i=1;i<=LINKS;i++) {
    float t=i/(float)LINKS;
    float a=x[i],b=y[i],c=z[i];
    oldX[i]=a; oldY[i]=b; oldZ[i]=c;
    float pressure=drag*(.39f+t*.82f)+gust*t;
    x[i]+=(a-px[i])*damping+(cross*(.3f+t)*(front?.16f:1)+side*pressure*(front?.016f:.075f)-a*.0038f);
    y[i]+=(b-py[i])*damping+(front?.046f:.033f)-down*(front?.18f:1);
    z[i]+=(c-pz[i])*damping+(front?.005f+gait*.009f+pressure*.017f-c*.0017f:.003f+pressure-c*.00032f);
    px[i]=a;py[i]=b;pz[i]=c;
   }
   // Distance constraints distribute tension in both directions, with a pinned collar.
   for(int pass=0;pass<8;pass++) {
    for(int i=LINKS;i>=1;i--) {
     float a=x[i]-x[i-1],b=y[i]-y[i-1],c=z[i]-z[i-1];
     float f=(1-length/(float)Math.sqrt(Math.max(.000001f,a*a+b*b+c*c)))*(i==1?1:.5f);
     x[i]-=a*f;y[i]-=b*f;z[i]-=c*f;
     if(i>1){x[i-1]+=a*f;y[i-1]+=b*f;z[i-1]+=c*f;}
    }
    // A moving collar lifts the first segment, leaving the train free to lag.
    float lift=front?0:Math.min(.82f,drag*8.7f);
    float dx=0,dy=(float)Math.sqrt(1-lift*lift),dz=lift;
    for(int i=1;i<=LINKS;i++) {
     float a=x[i]-x[i-1],b=y[i]-y[i-1],c=z[i]-z[i-1];
     b=Math.max(length*.23f,b);
     c=Math.max(front?gait*length*.24f:0,c);
     a=Math.max(-length*.45f,Math.min(length*.45f,a));
     float inv=1/(float)Math.sqrt(a*a+b*b+c*c);
     a*=inv;b*=inv;c*=inv;
     float dot=a*dx+b*dy+c*dz;
     if(dot<.96f) {
      float blend=.2828f/(float)Math.sqrt(2-2*dot);
      a=dx+(a-dx)*blend;b=dy+(b-dy)*blend;c=dz+(c-dz)*blend;
     }
     inv=1/(float)Math.sqrt(a*a+b*b+c*c);
     dx=a*inv;dy=b*inv;dz=c*inv;
     x[i]=x[i-1]+length*dx;
     y[i]=y[i-1]+length*dy;
     z[i]=z[i-1]+length*dz;
    }
   }
  }
  float read(float[] before,float[] current,int row,float alpha) {
   int i=row>>1;
   float a=before[i]+alpha*(current[i]-before[i]);
   if((row&1)==0)return a;
   float b=before[i+1]+alpha*(current[i+1]-before[i+1]);
   int l=Math.max(0,i-1),r=Math.min(LINKS,i+2);
   float low=before[l]+alpha*(current[l]-before[l]);
   float high=before[r]+alpha*(current[r]-before[r]);
   return (a+b)*.5f+(i==0||i==LINKS-1?0:(a+b-low-high)*.0625f);
  }
  float X(int row,float alpha){return read(oldX,x,row,alpha);}
  float Y(int row,float alpha){return read(oldY,y,row,alpha);}
  float Z(int row,float alpha){return read(oldZ,z,row,alpha);}
 }
 final Chain[] cloth={new Chain(23.6f,-1,false),new Chain(23.6f,0,false),new Chain(23.6f,1,false),
                      new Chain(11.1f,-1,true),new Chain(11.1f,1,true)};
 private double last=-1,remainder;
 float alpha,turn,clearance;
 // Signed pose angles in model space, distinct from the cape's rear clearance.
 float rightPitch,leftPitch;
 private float stridePeak;
 private float previousRun,previousSide,capeDrag;
 private static float pitch(float angle) {
  if(!Float.isFinite(angle))return 0;
  return Math.max(-1.28f,Math.min(1.28f,angle))*.91f;
 }
 void advance(double now,float run,float fall,float side,float rightLeg,float leftLeg,boolean flying) {
  if(!Double.isFinite(now))return;
  rightPitch=pitch(rightLeg);
  leftPitch=pitch(leftLeg);
  if(now==last)return;
  double elapsed=now-last;
  if(last<0||elapsed<0||elapsed>5||!Float.isFinite(run+fall+side+rightLeg+leftLeg)) {
   for(Chain c:cloth)c.reset();
   capeDrag=previousRun=previousSide=alpha=turn=clearance=stridePeak=0;remainder=0;last=now;
   return;
  }
  last=now;
  remainder+=elapsed*6;
  run=Math.min(.65f,run);
  side=Math.max(-1,Math.min(1,side));
  fall=Math.max(-1,Math.min(1,fall));
  while(remainder>=1-1e-8) {
   remainder-=1;
   double time=(now-remainder/6)*.05;
   previousRun+=(run-previousRun)*.094f;
   float speed=Math.max(0,previousRun-.012f);
   float drag=(flying?.146f:Math.min(.133f,speed*(.114f+.34f*speed)))+Math.max(0,fall)*.019f;
   // Keep the collar under tension while the trailing edge settles.
   capeDrag+=(drag-capeDrag)*(drag>capeDrag?.15f:.037f);
   float lateral=-side*.015f-(side-previousSide)*.05f;
   previousSide=side;
   turn+=(side-turn)*.044f;
   // Hold a smooth envelope across the zero crossing of the two legs.
   float angle=Math.min(1.1f,Math.max(Math.abs(rightLeg),Math.abs(leftLeg)));
   stridePeak=Math.max(angle,stridePeak*(previousRun<.05f?.935f:.995f));
   clearance+=((float)Math.sin(stridePeak)*9.4f-clearance)*.087f;
   for(Chain c:cloth) {
    float wind=(float)(Math.sin(time*2.3+c.side*1.3)+.44*Math.sin(time*4.8-c.side))*(.0015f+previousRun*.013f);
    c.step(c.front?drag:capeDrag,lateral,fall*.014f,Math.min(.85f,speed*2.45f)+.62f*Math.max(0,-(c.side<0?rightLeg:leftLeg)),wind);
   }
  }
  alpha=(float)Math.max(0,remainder);
 }
}

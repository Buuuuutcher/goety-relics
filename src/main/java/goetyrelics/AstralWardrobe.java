package goetyrelics;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.WeakHashMap;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

/** Player pixels, Y down, back facing +Z. UVs use a 64-unit design grid on the 128px costume sheets. */
final class AstralWardrobe {
 private static final int FULL=0xf000f0;
 private static final RenderType CROWN=skin("crown"), CROWN_LIGHT=skin("crown_light"),
     COAT=skin("robe"), STARS=skin("robe_light"), HALO=skin("halo");
 private static RenderType skin(String name) {
  return RenderType.m_110458_(new ResourceLocation("goetyrelics","textures/entity/astral_"+name+".png"));
 }
 private static final WeakHashMap<LivingEntity,AstralWardrobe> MODELS=new WeakHashMap<>();
 private final AstralDrape cloth=new AstralDrape();
 private PoseStack.Pose pose;
 private VertexConsumer out;
 private int frame;
 private boolean mask;
 private int light;
 private float age;

 static void render(String key,HumanoidModel<?> model,LivingEntity entity,MultiBufferSource buffers,
                    PoseStack p,int light,float partial) {
  boolean head=key.equals("astral_crown");
  var bone=head?model.f_102808_:model.f_102810_;
  if(!bone.f_104207_) return;
  AstralWardrobe w=MODELS.computeIfAbsent(entity,e->new AstralWardrobe());
  double now=entity.f_19797_+(double)partial;
  w.age=(float)(now%12566.370614359);
  p.m_85836_();
  try {
   bone.m_104299_(p);
   w.pose=p.m_85850_();
   float r=entity.m_6844_(EquipmentSlot.HEAD).m_41619_()?4.68f:5.3f;
   if(!head) {
    float dx=(float)(entity.m_20185_()-entity.f_19854_),dz=(float)(entity.m_20189_()-entity.f_19856_);
    float yaw=entity.f_20883_*.017453293f;
    var velocity=entity.m_20184_();
    float speed=(float)Math.max(Math.hypot(dx,dz),Math.hypot(velocity.f_82479_,velocity.f_82481_));
    w.cloth.advance(now,speed,(float)(entity.f_19855_-entity.m_20186_()),
        (dx*cos(yaw)+dz*sin(yaw))*3+sin((entity.f_20883_-entity.f_20884_)*.017453293f),
        model.f_102813_.f_104203_,model.f_102814_.f_104203_,entity.m_21255_());
    w.obstacles(entity,yaw);
    w.floor=entity.m_20096_()?23.85f-bone.f_104201_:100;
    w.drape(entity.m_6844_(EquipmentSlot.CHEST).m_41619_()?3.08f:3.72f, bone.f_104203_);
   }
   boolean casting=entity.m_6117_() && entity.m_21211_().m_41720_() instanceof com.Polarice3.Goety.api.items.magic.IWand;
   w.frame=AstralMaterial.frame(now,casting,entity.m_20142_());
   for(int pass=0;pass<2;pass++) {
    w.mask=pass==1;
    w.light=pass==0?light:FULL;
    w.out=buffers.m_6299_(head?(w.mask?CROWN_LIGHT:CROWN):(w.mask?STARS:COAT));
    if(head) w.diadem(r); else w.mantle(pass);
   }
  } finally {
   p.m_85849_();
   w.pose=null; w.out=null;
  }
  if(head && Rules.enabled(key)) {
   p.m_85836_();
   try {
    p.m_252880_(bone.f_104200_/16,(bone.f_104201_-16.85f+.36f*sin(w.age*.09f))/16,bone.f_104202_/16);
    w.pose=p.m_85850_();
    w.out=buffers.m_6299_(HALO);
    w.mask=false;
    w.light=FULL;
    w.halo();
   } finally {
    p.m_85849_();
    w.pose=null; w.out=null;
   }
  }
 }
 private int sampledTick=Integer.MIN_VALUE;
 // Bound the work to six short block rays per worn robe per tick, never per frame.
 private void obstacles(LivingEntity e,float yaw) {
  if(sampledTick==e.f_19797_)return;
  sampledTick=e.f_19797_;
  double sx=sin(yaw),cz=cos(yaw);
  for(int k=0;k<3;k++) {
   float cap=32;
   if(!e.m_21255_() && !e.m_6069_()) {
    double side=(k-1)*.46;
    double x=e.m_20185_()-cz*side,z=e.m_20189_()-sx*side;
    for(int j=0;j<2;j++) {
     double y=e.m_20186_()+.23+.62*j;
     Vec3 from=new Vec3(x,y,z),to=new Vec3(x+sx*2,y,z-cz*2);
     var hit=e.m_9236_().m_45547_(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,e));
     if(hit.m_6662_()==HitResult.Type.BLOCK) {
      Vec3 v=hit.m_82450_();
      cap=Math.min(cap,(float)Math.hypot(v.f_82479_-x,v.f_82481_-z)*16-.48f);
     }
    }
   }
   limit[k]=Math.min(cap,limit[k]+3);
  }
 }
 private static float sin(float a){return (float)Math.sin(a);}
 private static float cos(float a){return (float)Math.cos(a);}
 private void point(float x,float y,float z,float u,float v,float nx,float ny,float nz) {
  float tu=u/64,tv=v/64;
  // Use the halo's ordinary full-bright entity path, including under shader packs.
  if(mask) {
   tu=(tu+(frame&7))*.125f;
   tv=(tv+(frame>>3))*.125f;
  }
  out.m_252986_(pose.m_252922_(),x/16,y/16,z/16)
      .m_6122_(255,255,255,255)
      .m_7421_(tu,tv).m_86008_(OverlayTexture.f_118083_).m_85969_(light)
      .m_252939_(pose.m_252943_(),nx,ny,nz).m_5752_();
 }
 // Extruded convex plate. The same local outline can sit on a temple or a shoulder.
 private void plate(float x,float y,float z,float width,float height,float depth,float slope,int mat,boolean side) {
  float u=mat*4+.25f;
  for(int face=0;face<6;face++) {
   for(int n=0;n<4;n++) {
    int i=BOX[face*4+n];
    float dx=((i&1)==0?-.5f:.5f)*width;
    float dy=((i&2)==0?-.5f:.5f)*height+dx*slope;
    float dz=((i&4)==0?-.5f:.5f)*depth;
    int axis=face/2;
    float sign=(face&1)==0?-1:1;
    float nx=axis==1?sign:0,ny=axis==2?sign:0,nz=axis==0?sign:0;
    point(x+(side?-dz:dx),y+dy,z+(side?dx:dz),u+(n>=2?3.5f:0),
        50.35f+(n==1||n==2?11.1f:0),side?-nz:nx,ny,side?nx:nz);
   }
  }
 }
 private static final int[] BOX={0,2,3,1, 5,7,6,4, 4,6,2,0, 1,3,7,5, 4,0,1,5, 2,6,7,3};
 // The rows form a solid stepped diamond. Every row shares one 10x10 UV grid.
 private static final int RUBY=0,AMETHYST=1,AQUA=2;
 private void gem(float x,float y,float z,float unit,int type,int sign,boolean side) {
  int reach=type==RUBY?4:3;
  for(int row=-reach;row<=reach;row++) {
   int w=5-Math.abs(row);
   int top=row==-reach?-5:row<=0?row-1:row;
   int bottom=row==reach?5:row>=0?row+1:row;
   stoneBlock(x,y,z,unit,type,sign,side,-w,w,top,bottom,-.46f,.4f);
  }
  // A low table catches light without duplicating the highlight on each step.
  stoneBlock(x,y,z,unit,type,sign,side,-2,2,-2,2,.4f,.76f);
 }
 private void stoneBlock(float x,float y,float z,float unit,int type,int sign,boolean side,
                         int left,int right,int top,int bottom,float back,float front) {
  int outward=side?-sign:sign;
  boolean table=back>0;
  for(int face=0;face<6;face++) {
   if(table && face==(outward>0?0:1))continue;
   int axis=face/2;
   float dir=(face&1)==0?-1:1;
   float nx=axis==1?dir:0,ny=axis==2?dir:0,nz=axis==0?dir:0;
   // Only draw the exposed ledges between two neighbouring rows.
   if(!table && axis==2 && (dir<0?top>=0:bottom<=0))continue;
   int pieces=!table && axis==2 && top!=-5 && bottom!=5?2:1;
   for(int part=0;part<pieces;part++) {
    float lo=pieces==1||part==0?left:right-1;
    float hi=pieces==1||part==1?right:left+1;
    for(int n=0;n<4;n++) {
     int i=BOX[face*4+n];
     float a=(i&1)==0?lo:hi,b=(i&2)==0?top:bottom;
     boolean outer=((i&4)!=0)==(outward>0);
     float depth=outward*unit*(outer?front:back);
     float u=a,v=b;
     if(axis==1)u-=dir*(outer?.08f:.92f);
     if(axis==2)v-=dir*(outer?.08f:.92f);
     point(x+(side?-depth:a*unit*.32f),y+b*unit*.38f,z+(side?a*unit*.32f:depth),
         28+8*type+u*.496f,55+v*.496f,side?-nz:nx,ny,side?nx:nz);
    }
   }
  }
 }
 // Stepped bezels use the same half-pixel modules on the brow and the clasp.
 private void star(float x,float y,float z,float r,int sign) {
  float u=r*.25f;
  for(int i=-2;i<=2;i++) {
   float w=(8-2*Math.abs(i))*u;
   plate(x,y+i*u,z,w,u,.84f,0,Math.abs(i)==2?5:4,false);
  }
  plate(x,y,z+sign*.45f,4.8f*u,3.7f*u,.32f,0,2,false);
  for(int s=-1;s<=1;s+=2){
   plate(x,y+s*2.94f*u,z,1.9f*u,.92f*u,.69f,0,4,false);
   plate(x+s*3.15f*u,y,z+sign*.48f,u,u,.24f,0,5,false);
  }
  gem(x,y,z+sign*.72f,1.11f*u,RUBY,sign,false);
 }
 // Rotated square sections. Overlap the ends at each bend to keep a solid elbow.
 private void horn(float x,float y,float z,float X,float Y,float Z,float w,int mat) {
  section(x,y,z,X,Y,Z,w,w,mat,false);
 }
 // A rigid rectangular prism. Side-facing pieces use Z as their transverse axis.
 private void section(float x,float y,float z,float X,float Y,float Z,float width,float depth,int mat,boolean side) {
  float bx=x-X,by=y-Y,bz=z-Z;
  float len=(float)Math.sqrt(bx*bx+by*by+bz*bz);
  bx/=len;by/=len;bz/=len;
  if(side) {
   float tmp=bx;
   bx=bz;bz=-tmp;
  }
  float inv=1/(float)Math.sqrt(bx*bx+by*by);
  float ax=by*inv,ay=-bx*inv;
  float cx=ay*bz,cy=-ax*bz,cz=ax*by-ay*bx;
  for(int face=0;face<6;face++){
   int axis=face/2;
   float sign=(face&1)==0?-1:1;
   float nx=sign*(axis==0?cx:axis==1?ax:bx);
   float ny=sign*(axis==0?cy:axis==1?ay:by);
   float nz=sign*(axis==0?cz:axis==1?0:bz);
   for(int n=0;n<4;n++) {
    int i=BOX[face*4+n];
    float u=((i&1)==0?-.5f:.5f)*width;
    float v=(i&2)==0?-len-.12f:.12f;
    float h=((i&4)==0?-.5f:.5f)*depth;
    float dx=ax*u+bx*v+cx*h,dz=bz*v+cz*h;
    point(x+(side?-dz:dx),y+ay*u+by*v+cy*h,z+(side?dx:dz),
        4*mat+.25f+(n>=2?3.5f:0),50.35f+(n==1||n==2?11.1f:0),side?-nz:nx,ny,side?nx:nz);
   }
  }
 }
 private void moonClasp(float z) {
  plate(0,-7.84f,z-.59f,4.12f,1.86f,.56f,0,2,false);
  plate(0,-8.98f,z-.59f,2.56f,.46f,.56f,0,2,false);
  plate(0,-6.67f,z-.59f,2.93f,.51f,.56f,0,2,false);
  for(int s=-1;s<=1;s+=2) {
   section(0,-6.48f,z,1.28f*s,-6.87f,z,.84f,.62f,4,false);
   section(1.28f*s,-6.87f,z,1.96f*s,-7.68f,z,.65f,.56f,4,false);
   section(1.96f*s,-7.68f,z,2.10f*s,-8.60f,z,.41f,.48f,5,false);
   section(0,-6.72f,z+.33f,1.28f*s,-7.10f,z+.33f,.24f,.14f,5,false);
  }
  plate(0,-8.20f,z-.09f,.41f,1.67f,.49f,0,5,false);
  plate(0,-8.20f,z+.03f,1.19f,.43f,.46f,0,5,false);
 }

 private void bookClasp(float z) {
  for(int s=-1;s<=1;s+=2) {
   float tilt=-.20f*s;
   plate(1.16f*s,.86f,z,2.36f,2.49f,.67f,tilt,2,false);
   for(int edge=-1;edge<=1;edge+=2)
    plate(1.16f*s,.86f+edge*1.18f,z+.27f,2.38f,.23f,.32f,tilt,4,false);
   plate(1.09f*s,.81f,z+.37f,2.07f,1.94f,.24f,tilt,5,false);
   plate(1.10f*s,.48f,z+.51f,1.36f,.20f,.10f,tilt,3,false);
   plate(.91f*s,1.06f,z+.51f,.97f,.20f,.10f,tilt,4,false);
  }
  plate(0,1.07f,z+.37f,.32f,2.52f,.35f,0,4,false);
  plate(0,2.03f,z+.55f,.40f,1.50f,.16f,0,2,false);
  plate(0,2.71f,z+.56f,.44f,.26f,.20f,0,5,false);
 }

 private void diadem(float r) {
  float brow=-r-.72f;
  for(int s=-1;s<=1;s+=2) {
   float temple=s*(r+.37f);
   // Stepped brow and inset temple sockets.
   for(int i=0;i<3;i++) {
    float x=s*(.89f+i*1.58f),y=-6.14f-.49f*i,z=brow+i*.09f;
    plate(x,y,z,1.84f,1.33f,.87f,0,3,false);
    plate(x,y+.54f,z-.47f,1.85f,.45f,.28f,0,4,false);
    plate(x,y-.63f,z-.46f,1.83f,.38f,.24f,0,5,false);
   }
   // The horn opens out above the brow, sweeps back and turns in at the cap.
   float root=temple-s*.84f;
   horn(root,-7.06f,brow+.28f,root+1.35f*s,-9.28f,brow+1.03f,1.87f,4);
   horn(root+.07f*s,-7.19f,brow+.32f,root+.47f*s,-7.86f,brow+.55f,2.16f,3);
   horn(root+.46f*s,-7.83f,brow+.54f,root+.65f*s,-8.14f,brow+.65f,2.21f,5);
   horn(root+1.31f*s,-9.18f,brow+.97f,root+1.43f*s,-10.96f,brow+2.43f,1.54f,4);
   horn(root+1.44f*s,-10.85f,brow+2.34f,root+.39f*s,-11.99f,brow+3.85f,1.16f,4);
   horn(root+.48f*s,-11.93f,brow+3.74f,root-.48f*s,-12.24f,brow+4.4f,.91f,5);
   gem(root,-7.44f,brow-.85f,.44f,AMETHYST,-1,false);
   section(temple,-7.63f,-r,temple,-5.73f,1.61f,1.14f,.85f,2,true);
   section(temple,-5.73f,1.4f,temple,-7.59f,r+.12f,.91f,.75f,4,true);
   // Shorter temple branch, following the same sweep without pointed fins.
   float q=temple+.38f*s;
   horn(q,-6.58f,-2.57f,q+.92f*s,-8.24f,-.18f,1.48f,3);
   horn(q+.89f*s,-8.16f,-.27f,q+1.06f*s,-9.11f,2.02f,1.28f,4);
   horn(q+1.05f*s,-9.06f,1.91f,q+.48f*s,-9.27f,3.47f,.92f,5);
   gem(q+.78f*s,-6.84f,-2.49f,.42f,AQUA,s,true);
   section(temple,-7.42f,r+.13f,.27f*s,-6.15f,r+.6f,.94f,.68f,4,false);
   section(temple,-7.46f,r+.13f,1.07f*s,-8.47f,r+.28f,.89f,.74f,3,false);
   float drop=temple+s*.78f,z=-2.87f+.32f*sin(age*.085f+s);
   section(drop,-6.98f,-2.87f,drop,-3.05f,z,.25f,.27f,5,true);
   gem(drop,-3.08f,z,.41f,AQUA,s,true);
  }
  star(0,-8.36f+.10f*sin(age*.075f),brow-.75f,2.04f,-1);
  moonClasp(r+1.24f);
 }
 // A broken gilt rim with orbiting rune tablets and a tilted inner ecliptic.
 private void halo() {
  // Suspended octahedral focus. The rim and the core move on different periods.
  for(int s=-1;s<=1;s+=2)for(int j=0;j<4;j++)for(int k=0;k<4;k++){
   float t=age*.034f+(k<2?j:j+1)*1.5707963f;
   boolean tip=k==1||k==2;
   float radius=tip?.04f:1.43f;
   point(radius*cos(t),(tip?s*2.43f:0)+.19f*sin(age*.11f),radius*sin(t),
        8.1f+(k<2?0:7.8f),tip?.1f:1.93f,0,-1,0);
  }
  for(int layer=0;layer<2;layer++) {
   float spin=age*(layer==0?.009f:-.016f);
   float radius=layer==0?8.6f:5.95f;
   for(int i=0;i<40;i++){
    if(layer==0 && i%4==3)continue;
    float a=spin+i*.15707963f;
    for(int face=0;face<(layer==0?2:1);face++)for(int k=0;k<4;k++){
     boolean edge=k==1||k==2;
     float t=a+(k>=2?.15707963f:0);
     float r=radius-(face==1 && edge?.83f:0);
     float x=r*cos(t),z=r*sin(t);
     float y=layer==0?.24f*z:-.32f*z+.20f*x*sin(age*.012f);
     point(x,y+(face==0 && edge?.55f:0),z,(layer*8)+(k>=2?7.85f:.15f),edge?7.85f:.15f,0,-1,0);
    }
   }
   for(int i=0;i<(layer==0?10:1);i++){
    float t=spin+(i*4+3.5f)*.15707963f;
    float x=radius*cos(t),z=radius*sin(t);
    float y=.24f*z+.19f*sin(age*.095f+i*1.8849556f);
    for(int k=0;k<4;k++){
     float u=k<2?-1:1,v=k==0||k==3?-1:1;
     if(layer==0)point(x-1.44f*u*sin(t),y+1.64f*v,z+1.44f*u*cos(t),
         9*(i%5)+4.5f+4.49f*u,38.5f+13*(i/5)+6.49f*v,0,-1,0);
     else point(5.9f*(u*cos(t)-v*sin(t)),-.22f+.96f*(u*sin(t)+v*cos(t)),5.9f*(u*sin(t)+v*cos(t)),
         48+16*u,16+16*v,0,-1,0);
    }
   }
  }
 }

 private static final int N=AstralDrape.N, COLS=8;
 private static final class Node {
  float x,y,z;
  void set(float x,float y,float z){this.x=x;this.y=y;this.z=z;}
 }
 private static Node[][] grid(int rows,int cols) {
  Node[][] g=new Node[rows][cols];
  for(Node[] row:g) for(int i=0;i<cols;i++) row[i]=new Node();
  return g;
 }
 private final Node[][] cape=grid(N+1,COLS+1),coat=grid(N+1,16);
 private float depth,floor=100;
 private final float[] limit={32,32,32};
 private void aboveFloor(Node n,float cb,float sb) {
  float excess=n.y*cb-n.z*sb-floor;
  if(excess>0){n.y-=excess*cb;n.z+=excess*sb;}
 }
 // Compute one continuous wrap and a separate outer shell once per frame.
 private void drape(float d,float crouch) {
  depth=d;
  float a=cloth.alpha,cb=cos(crouch),sb=sin(crouch);
  for(int i=0;i<=N;i++) {
   float t=i/(float)N,hem=Math.max(0,2*t-1);
   float width=5.48f+.39f*hem;
   Node[] row=coat[i];
   for(int s=-1;s<=1;s+=2) {
    var panel=cloth.cloth[s<0?3:4];
    int k=Math.max(0,2*i-N);
    // Keep the side seam hanging. Only the panel over the moving thigh lifts.
    float x=s*width+panel.X(k,a)*.4f;
    // Knee-length lining underneath two long open skirts. The ankle can
    // clear the opening without lifting the entire hem on every stride.
    float drop=hem*11.1f;
    float angle=s<0?cloth.rightPitch:cloth.leftPitch;
    float sn=sin(angle);
    float base=10.4f*Math.min(1,2*t);
    float fold=(panel.Z(k,a)-hem)*.18f;
    float reach=Math.max(0,drop-1.6f);
    float step=reach*sn*.13f;
    float seam=drop-hem*hem*1.08f;
    float trail=hem*.42f+step;
    float sideY=base+seam*cb+trail*sb,sideZ=trail*cb-seam*sb;
    float widen=Math.min(1,hem*1.9f);
    float inner=s*(1.72f+2.48f*widen);
    float drape=drop-.64f*hem*hem;
    float fz=step-.5f*hem-fold,rz=step+.81f*hem;
    row[s<0?0:5].set(inner,base+drape*cb+fz*sb,-d+fz*cb-drape*sb);
    row[s<0?1:4].set(x,sideY,sideZ-d);
    row[s<0?2:3].set(x+s*.22f,sideY,sideZ+d-.32f);
    row[s<0?10:11].set(inner,base+drape*cb+rz*sb,d-.32f+rz*cb-drape*sb);
   }
   // Short split tunic panels can slip past one another at the centre.
   for(int k=0;k<4;k++) {
    boolean front=k<2,right=(k&1)==0;
    float sign=front?-1:1;
    float pitch=right?cloth.rightPitch:cloth.leftPitch;
    float angle=sign*Math.min(.98f,Math.max(0,pitch*sign));
    float layer=hem*7.6f;
    float sn=sin(angle),cs=cos(angle),swing=Math.max(0,layer-1.6f);
    float offset=2.34f*(swing/6f);
    float down=layer+swing*(cs-1)-offset*sign*sn;
    float travel=swing*sn+offset*sign*(cs-1)+sign*hem*.32f;
    float y=10.4f*Math.min(1,2*t)+down*cb+travel*sb;
    float z=sign*d+travel*cb-down*sb;
    float w=1.72f+2.48f*Math.min(1,hem*1.9f);
    int l=k<2?6+k*2:12+(k-2)*2;
    row[l].set(right?-w:0,y,z);
    row[l+1].set(right?0:w,y,z);
   }
   if(i>N/2)for(Node n:row)aboveFloor(n,cb,sb);
   for(int c=0;c<=COLS;c++) {
    float across=c*.25f-1,h=Math.abs(across);
    var mid=cloth.cloth[1];var edge=cloth.cloth[c<4?0:2];
    float dx=(1-h)*mid.X(i,a)+h*edge.X(i,a);
    float dy=(1-h)*mid.Y(i,a)+h*edge.Y(i,a);
    float dz=(1-h)*mid.Z(i,a)+h*edge.Z(i,a);
    // Undo body pitch below the yoke. The torso still pushes the cloth out to the waist.
    // Opposite edges trail turns by different amounts. Pin the shoulder seam.
    float twist=across*cloth.turn*t*t;
    dz=Math.max(0,dz+twist*3.35f);
    dy-=twist*1.25f;
    float yy=dy*cb+dz*sb,zz=dz*cb-dy*sb;
    float barrier=-Math.max(0,dy-10.4f)*sb;
    float fold=(1-across*across)*.55f+((c&1)==0?0:.32f);
    // The top seam is buried in the yoke, independent of the moving links.
    float release=Math.min(1,i*.40f);
    float leg=Math.max(0,Math.min(1,(dy-10.4f)/11.1f))*cloth.clearance;
    float inner=barrier+leg*cb+.33f;
    float z=d+.46f+release*(.29f+fold+Math.max(zz,barrier+dz*.81f));
    float wall=limit[1]+h*(limit[c<4?0:2]-limit[1]);
    float bound=(wall-(yy-.55f)*sb)/Math.max(.5f,cb);
    if(i>0)z=Math.max(d+.46f+inner,Math.min(z,bound));
    Node n=cape[i][c];
    n.set(across*(8.31f+2.03f*t+.69f*sin(t*3.1415927f))+dx,yy-.55f,z);
    if(i>N/2)aboveFloor(n,cb,sb);
   }
  }
  // Shorten alternate tips along the actual fold, including in flight.
  for(int c=0;c<=COLS;c++) {
   for(int i=N;i>N/2;i--) {
    Node n=cape[i][c],prev=cape[i-1][c];
    float amount=(.13f*Math.abs(c-4)+((c&1)==0?0:.43f))*(2*i-N)/N;
    n.set(n.x+amount*(prev.x-n.x),n.y+amount*(prev.y-n.y),n.z+amount*(prev.z-n.z));
   }
  }
 }
 private void vertex(Node n,float u,float v,float nx,float nz,float offset) {
  point(n.x,n.y,n.z+offset,u,v,nx,0,nz);
 }
 private void strip(Node[][] mesh,int i,int c,float u,float v,float w,float h,float nx,float nz,float offset) {
  vertex(mesh[i][c],u,v,nx,nz,offset);
  vertex(mesh[i][c+1],u+w,v,nx,nz,offset);
  vertex(mesh[i+1][c+1],u+w,v+h,nx,nz,offset);
  vertex(mesh[i+1][c],u,v+h,nx,nz,offset);
 }
 private void clothHalf(int i,int l,int r,float u,float v,float w,float h,float normal) {
  vertex(coat[i][l],u,v,0,normal,0);
  vertex(coat[i][r],u+w,v,0,normal,0);
  vertex(coat[i+1][r],u+w,v+h,0,normal,0);
  vertex(coat[i+1][l],u,v+h,0,normal,0);
 }
 private void rim(Node a,Node b) {
  vertex(a,1,15,0,1,0);vertex(b,1,16,0,1,0);
  vertex(b,2,16,0,-1,-.23f);vertex(a,2,15,0,-1,-.23f);
 }
 private void mantle(int pass) {
  float d=depth;
  plate(0,-.08f,d+.28f,16.9f,2.23f,1.52f,0,2,false);
  for(int s=-1;s<=1;s+=2) {
   // Fold the velvet up behind the head, then turn the gold piping around the corner.
   float back=d+1.52f;
   section(.13f*s,-.74f,back,3.66f*s,-1.67f,back+.11f,2.6f,1.08f,2,false);
   section(3.49f*s,-1.65f,back+.13f,5.21f*s,-2.69f,back-.38f,2.36f,1.23f,3,false);
   section(.08f*s,-2.01f,back+.32f,3.57f*s,-2.93f,back+.44f,.49f,.67f,4,false);
   section(3.49f*s,-2.91f,back+.44f,4.93f*s,-3.79f,back-.07f,.53f,.71f,4,false);
   section(5.16f*s,-2.67f,back-.32f,5.34f*s,-2.23f,.95f,2.14f,1.14f,2,true);
   section(5.34f*s,-2.23f,1,5.37f*s,-.44f,-2.48f,2.06f,1.07f,3,true);
   section(5.24f*s,-3.74f,back-.24f,5.44f*s,-3.27f,1.17f,.47f,.87f,4,true);
   section(5.44f*s,-3.27f,1.17f,5.47f*s,-1.47f,-2.46f,.46f,.79f,4,true);
   for(int i=0;i<3;i++) {
    float x=(7.01f-.32f*i)*s,y=3.42f-1.78f*i,z=d+.52f+.27f*i;
    section(x-2.76f*s,y-.94f,0,x+2.56f*s,y+.94f,0,2.12f,2*z,1+i,false);
    section(x-3.05f*s,y+.04f,0,x+2.26f*s,y+1.92f,0,.43f,2*z+.14f,4,false);
   }
   // Continuous V front. Roll the two piping lines over the shoulder seam.
   float zf=-d-1.26f;
   section(.32f*s,3.31f,zf,5.85f*s,-.58f,zf-.14f,2.04f,.78f,3,false);
   section(.49f*s,3.15f,zf-.41f,5.76f*s,-.56f,zf-.55f,.86f,.17f,2,false);
   section(.26f*s,2.44f,zf-.46f,5.31f*s,-1.14f,zf-.58f,.38f,.29f,4,false);
   section(.88f*s,4.11f,zf-.46f,6.35f*s,.26f,zf-.58f,.52f,.32f,5,false);
   section(5.71f*s,-.49f,zf-.13f,6.95f*s,-.86f,zf+.47f,1.91f,.81f,3,false);
   section(6.28f*s,.31f,zf-.57f,7.14f*s,.05f,zf-.12f,.5f,.29f,4,false);
   section(5.29f*s,-1.12f,zf-.59f,6.66f*s,-1.61f,zf-.07f,.38f,.29f,4,false);
   // A slack chain from the central setting to the shoulder stones.
   section(1.26f*s,3.88f,zf-.29f,3.27f*s,4.96f,zf-.14f,.24f,.27f,4,false);
   section(3.24f*s,4.95f,zf-.14f,4.21f*s,4.7f,zf-.11f,.25f,.28f,5,false);
   section(4.17f*s,4.73f,zf-.11f,7.12f*s,2.46f,zf-.09f,.24f,.27f,4,false);

   gem(7.12f*s,2.46f,-d-1.31f,.48f,AMETHYST,-1,false);
   section(7.12f*s,2.82f,-d-1.32f,7.12f*s,6.33f,-d-1.13f,.31f,.32f,4,false);
   gem(7.12f*s,6.32f,-d-1.13f,.36f,AQUA,-1,false);
   section(.22f*s,1.74f,d+1.67f,4.56f*s,.57f,d+1.73f,1.23f,.57f,3,false);
   section(4.48f*s,.56f,d+1.72f,7.84f*s,.12f,d+1.46f,1.19f,.55f,3,false);
   section(.29f*s,2.33f,d+1.97f,4.65f*s,1.16f,d+2.02f,.48f,.4f,4,false);
   section(4.59f*s,1.14f,d+2.01f,7.91f*s,.72f,d+1.74f,.48f,.42f,4,false);
  }
  bookClasp(d+2.04f);
  // The four rays have flat gold terminals and stepped widths around a tilted socket.
  float y=3.38f,z=-d-2.05f;
  for(int s=-1;s<=1;s+=2) {
   section(0,y+.59f*s,z,0,y+1.96f*s,z,1.02f,.58f,4,false);
   section(0,y+1.83f*s,z,0,y+2.58f*s,z,.55f,.49f,5,false);
   section(.65f*s,y,z-.24f,1.83f*s,y,z-.24f,.87f,.53f,4,false);
   section(1.78f*s,y,z-.24f,2.31f*s,y,z-.24f,.49f,.46f,5,false);
  }
  section(-.72f,y-.72f,z-.25f,.72f,y+.72f,z-.25f,2.28f,.48f,5,false);
  section(-.53f,y-.53f,z-.51f,.53f,y+.53f,z-.51f,1.74f,.34f,2,false);
  gem(0,y,z-.79f,.56f,RUBY,-1,false);
  gem(0,6.72f,-d-1.25f,.4f,AMETHYST,-1,false);

  for(int i=0;i<N;i++) {
   float v=i*42f/N,h=42f/N;
   // Front and back tunic panels stop above the open skirts.
   clothHalf(i,6,7,48,40f*i/N,4,40f/N,-1);
   clothHalf(i,8,9,52,40f*i/N,4,40f/N,-1);
   strip(coat,i,0,42,v,6,h,0,-1,0);
   strip(coat,i,4,48,v,-6,h,0,-1,0);
   strip(coat,i,1,49,40+24f*i/N,14,24f/N,-1,0,0);
   strip(coat,i,3,49,40+24f*i/N,14,24f/N,1,0,0);
   clothHalf(i,2,10,49,40+24f*i/N,3,24f/N,1);
   clothHalf(i,12,13,52,40+24f*i/N,4,24f/N,1);
   clothHalf(i,14,15,56,40+24f*i/N,4,24f/N,1);
   clothHalf(i,11,3,60,40+24f*i/N,3,24f/N,1);
   for(int c=0;c<COLS;c++) {
    strip(cape,i,c,c*5,i*48f/N,5,48f/N,0,1,0);
    strip(cape,i,c,56+8f*c/COLS,1+38f*i/N,8f/COLS,38f/N,0,-1,-.23f);
    if(pass==0) {
     if(i==0||i==N-1)rim(cape[i==0?0:N][c],cape[i==0?0:N][c+1]);
    }
   }
   // Raised embroidered stoles share the cape's animated folds and taper at the tip.
   if(i<N-1) {
    for(int c=0;c<=COLS-1;c+=COLS-1)
     strip(cape,i,c,c==0?40:48,42+8f*i/(N-1),c==0?8:-8,8f/(N-1),0,1,.36f);
   }
   if(pass==0) {
    rim(cape[i][0],cape[i+1][0]);
    rim(cape[i][COLS],cape[i+1][COLS]);
   }
  }
 }
}

package goetyrelics;

import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="goetyrelics",bus=Mod.EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class SpectralHand extends EntityRenderer<PursuitHand> {
 private static final ResourceLocation SKIN=new ResourceLocation("goetyrelics","textures/entity/pursuit.png");
 private static final RenderType TYPE=RenderType.m_110473_(SKIN);
 private static final ModelPart MODEL=HandMesh.bake();
 private static final ModelPart[] joints=new ModelPart[15];
 private static final float[] rest=new float[15];
 static {
  for(int i=0;i<5;i++){
   var part=MODEL.m_171324_("palm");
   for(int j=0;j<3;j++){
    part=part.m_171324_("joint"+i+"_"+j);
    joints[i*3+j]=part;
    rest[i*3+j]=part.f_104203_;
   }
  }
 }
 private SpectralHand(EntityRendererProvider.Context context){super(context);}
 @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers event){
  event.registerEntityRenderer(PursuitHand.HAND.get(),SpectralHand::new);
 }
 @Override public ResourceLocation m_5478_(PursuitHand hand){return SKIN;}
 private static float ease(float x){
  x=Math.max(0,Math.min(1,x));
  return x*x*(3-2*x);
 }
 @Override public void m_7392_(PursuitHand hand,float yaw,float partial,PoseStack p,MultiBufferSource buffers,int light){
  float age=hand.f_19797_+partial;
  float since=hand.impact<0?0:age-hand.impact;
  float appear=ease(age/2),fade=ease(since/PursuitHand.FADE);
  float close=.55f*ease((age-3)/(PursuitHand.WINDUP-3))+.45f*ease(since/1.5f);
  float scale=(.64f+.42f*appear)*(1-.35f*fade);
  p.m_85836_();
  p.m_252781_(Axis.f_252436_.m_252977_(yaw));
  p.m_252781_(Axis.f_252403_.m_252977_(-12+18*close));
  p.m_85841_(scale,-scale,scale);
  for(int n=0;n<joints.length;n++){
   float curl=n>=12?.5f:(n%3==1?1.12f:.88f);
   joints[n].f_104203_=rest[n]-curl*close;
  }
  MODEL.m_104306_(p,buffers.m_6299_(TYPE),15728880,OverlayTexture.f_118083_,1,1,1,.85f*appear*(1-fade));
  p.m_85849_();
 }
}

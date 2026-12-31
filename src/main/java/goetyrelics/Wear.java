package goetyrelics;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.client.model.*;
import net.minecraft.client.renderer.*;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import top.theillusivec4.curios.api.client.*;
import com.mojang.blaze3d.vertex.PoseStack;
@Mod.EventBusSubscriber(modid="goetyrelics",bus=Mod.EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public class Wear implements ICurioRenderer{
 @SubscribeEvent public static void setup(net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent e){
 e.enqueueWork(()->{for(var i:GoetyRelics.items.values())CuriosRendererRegistry.register(i,Wear::new);});
 }
 public <T extends LivingEntity,M extends EntityModel<T>> void render(ItemStack s,top.theillusivec4.curios.api.SlotContext ctx,PoseStack p,net.minecraft.client.renderer.entity.RenderLayerParent<T,M> parent,MultiBufferSource buffers,int light,float a,float b,float c,float d,float e,float f){
 if(!(parent.m_7200_() instanceof HumanoidModel<?> m)||ctx.entity().m_20145_())return;

 Item item=s.m_41720_();
 String key=ItemIds.key(ForgeRegistries.ITEMS.getKey(item).m_135815_());
 boolean feet=key.equals("skip"),glove=item instanceof GoetyRelics.Glove||(item instanceof Pursuit&&!key.equals("ghost_ring")),wings=key.equals("wings");
 boolean ring=key.equals("ghost_ring")||key.equals("muster")||key.equals("legion")||key.equals("avarice");
 boolean head=key.equals("mirror");
 boolean slim=ctx.entity() instanceof net.minecraft.client.player.AbstractClientPlayer player && "slim".equals(player.m_108564_());
 var slot=feet?net.minecraft.world.entity.EquipmentSlot.FEET:head?net.minecraft.world.entity.EquipmentSlot.HEAD:net.minecraft.world.entity.EquipmentSlot.CHEST;
 boolean armor=!ctx.entity().m_6844_(slot).m_41619_();
 if(key.equals("astral_crown") || key.equals("astral_robe")){
  AstralWardrobe.render(key,m,ctx.entity(),buffers,p,light,c);
  return;
 }
 var model=pieces.computeIfAbsent(key,Wear::build);
 var buf=buffers.m_6299_(skins.computeIfAbsent(key,k->RenderType.m_110458_(new ResourceLocation("goetyrelics","textures/entity/"+k+".png"))));
 int ov=net.minecraft.client.renderer.texture.OverlayTexture.f_118083_;
 for(int n=0;n<(feet||glove||wings?2:1);n++){
  boolean left=ring?key.equals("legion"):n==1;
  var part=head?m.f_102808_:feet?(left?m.f_102814_:m.f_102813_):glove||ring?(left?m.f_102812_:m.f_102811_):m.f_102810_;
  if(!part.f_104207_)continue;
  p.m_85836_();
  part.m_104299_(p);
  if(wings){
   boolean spread=RelicEffects.hovering(ctx.entity())&&!ctx.entity().m_6144_();
   p.m_252880_((left?-1:1)*.065f,.135f,armor?.232f:.182f);
   p.m_252781_(com.mojang.math.Axis.f_252436_.m_252977_((left?1:-1)*(spread?10:55)));
   p.m_252781_(com.mojang.math.Axis.f_252403_.m_252977_((left?1:-1)*(spread?39:0)));
   if(left)p.m_85841_(-1,1,1);
  }else if(feet||glove||ring){
   float x=feet?0:(left?1:-1)*(slim?.5f:1f);
   float margin=armor?2.14f:.62f;
   float size=margin+(ring?.7f:0);
   p.m_252880_(x/16f,(feet?10:glove?8:key.equals("avarice")?8.1f:9.35f)/16f,0);
   p.m_85841_(((slim&&!feet?3:4)+size)/4,feet&&armor?1.14f:1,(4+size)/4);
  }else if(head){
   p.m_252880_(0,0,(armor?-5.1f:-4.56f)/16f);
  }else{
   float layer=switch(key){
    case "mandate" -> .86f;
    case "codex","drum" -> .38f;
    case "prism","balance","prison","ember","flute","watch","barrage","heart" -> .57f;
    default -> .09f;
   };
   p.m_252880_(0,0,((armor?-3.1f:-2.32f)-layer)/16f);
  }
  p.m_85841_(.5f,.5f,.5f);
  model.m_104301_(p,buf,light,ov);
  p.m_85849_();
 }
 }
 private final java.util.Map<String,RenderType> skins=new java.util.HashMap<>();
 private static final java.util.Map<String,ModelPart> pieces=new java.util.HashMap<>();
 // Model coordinates use half a player pixel. Each UV origin denotes one unfolded box.
 private static void cube(CubeListBuilder b,int u,int v,float x,float y,float z,int w,int h,int d){
  b.m_171514_(u,v).m_171481_(x,y,z,w,h,d);
 }
 private static ModelPart build(String key){
  var mesh=new MeshDefinition();
  var b=CubeListBuilder.m_171558_();
  switch(key){
   case "avarice","ghost_ring","muster" -> {
    cube(b, 0, 0, -4f, 0f, -4f, 8, 2, 8);
    cube(b, 32, 0, -2f, -1f, -5f, 4, 4, 1);
    cube(b, 42, 0, -1.5f, -0.5f, -5.8f, 3, 3, 1);
    cube(b, 50, 0, -1.25f, -0.25f, -6.02f, 1, 1, 1);
   }
   case "legion" -> {
    cube(b, 0, 0, -4f, 0f, -4f, 8, 2, 8);
    cube(b, 32, 0, -2f, -2f, -5f, 4, 7, 1);
    cube(b, 42, 0, -3f, -2f, -5.3f, 6, 1, 1);
    cube(b, 56, 0, -1f, 0f, -5.4f, 3, 1, 1);
    cube(b, 0, 10, -2f, 3f, -5.4f, 2, 1, 1);
   }
   case "veil","claw","grasp","bell" -> {
    cube(b, 0, 0, -4f, -3f, -4f, 8, 7, 8);
    cube(b, 0, 15, -4.5f, -5f, -4.5f, 9, 2, 9);
    cube(b, 0, 26, -4.5f, -4f, -4.65f, 9, 1, 9);
    cube(b, 36, 26, -2f, -2f, -4.6f, 4, 4, 1);
    cube(b, 46, 26, 2f, -2f, -5f, 1, 4, 1);
    cube(b, 46, 26, -3f, -2f, -5f, 1, 4, 1);
    cube(b, 50, 26, -1f, -3f, -5f, 2, 4, 1);
   }
   case "eclipse" -> {
    cube(b, 0, 0, -4f, -3f, -4f, 8, 7, 8);
    cube(b, 0, 15, -4.5f, -5f, -4.5f, 9, 2, 9);
    cube(b, 0, 26, -4.5f, -4f, -4.65f, 9, 1, 9);
    cube(b, 36, 26, -2f, -2f, -4.6f, 4, 4, 1);
    cube(b, 46, 26, 1f, 0f, -5f, 2, 1, 1);
    cube(b, 46, 26, -3f, 0f, -5f, 2, 1, 1);
    cube(b, 46, 26, -1f, -1f, -5f, 2, 1, 1);
   }
   case "skip" -> {
    cube(b, 0, 0, -4f, -5f, -4f, 8, 7, 8);
    cube(b, 32, 0, -4f, -6f, -4.09f, 8, 2, 8);
    cube(b, 0, 15, -4f, 2f, -5f, 8, 2, 9);
    cube(b, 0, 26, -4f, 3f, -5.15f, 8, 1, 9);
    cube(b, 34, 26, -2f, 0f, -4.4f, 4, 2, 1);
   }
   case "fault" -> {
    cube(b, 0, 0, 5f, 0f, -1f, 1, 4, 1);
    cube(b, 0, 0, -6f, 0f, -1f, 1, 4, 1);
    cube(b, 4, 0, 3f, 3f, -1f, 2, 2, 1);
    cube(b, 4, 0, -5f, 3f, -1f, 2, 2, 1);
    cube(b, 10, 0, 1f, 5f, -1f, 2, 1, 1);
    cube(b, 10, 0, -3f, 5f, -1f, 2, 1, 1);
    cube(b, 16, 0, -1f, 5f, -1.4f, 2, 2, 1);
    cube(b, 22, 0, -2f, 6f, -2f, 4, 2, 2);
    cube(b, 34, 0, -1.5f, 8f, -2f, 3, 3, 2);
    cube(b, 44, 0, -0.5f, 8f, -2.4f, 1, 2, 1);
    cube(b, 48, 0, -0.5f, 11f, -2f, 1, 2, 1);
   }
   case "caldera" -> {
    cube(b, 0, 0, 5f, 0f, -1f, 1, 4, 1);
    cube(b, 0, 0, -6f, 0f, -1f, 1, 4, 1);
    cube(b, 4, 0, 3f, 3f, -1f, 2, 2, 1);
    cube(b, 4, 0, -5f, 3f, -1f, 2, 2, 1);
    cube(b, 10, 0, 1f, 5f, -1f, 2, 1, 1);
    cube(b, 10, 0, -3f, 5f, -1f, 2, 1, 1);
    cube(b, 16, 0, -1f, 5f, -1.4f, 2, 2, 1);
    cube(b, 22, 0, -4f, 6f, -1.8f, 8, 2, 1);
    cube(b, 16, 0, 3f, 5f, -2f, 2, 2, 1);
    cube(b, 16, 0, -5f, 5f, -2f, 2, 2, 1);
    cube(b, 40, 0, 3.5f, 7f, -2f, 1, 3, 1);
    cube(b, 40, 0, -4.5f, 7f, -2f, 1, 3, 1);
    cube(b, 44, 0, 1.5f, 8f, -2f, 1, 4, 1);
    cube(b, 44, 0, -2.5f, 8f, -2f, 1, 4, 1);
    cube(b, 48, 0, -1.5f, 6f, -2.7f, 3, 3, 1);
    cube(b, 56, 0, -1.25f, 6.25f, -2.9200000000000004f, 1, 1, 1);
   }
   case "pact" -> {
    cube(b, 0, 0, 5f, 0f, -1f, 1, 4, 1);
    cube(b, 0, 0, -6f, 0f, -1f, 1, 4, 1);
    cube(b, 4, 0, 3f, 3f, -1f, 2, 2, 1);
    cube(b, 4, 0, -5f, 3f, -1f, 2, 2, 1);
    cube(b, 10, 0, 1f, 5f, -1f, 2, 1, 1);
    cube(b, 10, 0, -3f, 5f, -1f, 2, 1, 1);
    cube(b, 16, 0, -1f, 5f, -1.4f, 2, 2, 1);
    cube(b, 22, 0, -3f, 7f, -2f, 6, 4, 2);
    cube(b, 38, 0, -2f, 11f, -2f, 4, 2, 2);
    cube(b, 50, 0, 1f, 9f, -2.3f, 1, 1, 1);
    cube(b, 50, 0, -2f, 9f, -2.3f, 1, 1, 1);
    cube(b, 54, 0, -0.5f, 10f, -2.4f, 1, 1, 1);
   }
   case "reins" -> {
    cube(b, 0, 0, 5f, 0f, -1f, 1, 4, 1);
    cube(b, 0, 0, -6f, 0f, -1f, 1, 4, 1);
    cube(b, 4, 0, 3f, 3f, -1f, 2, 2, 1);
    cube(b, 4, 0, -5f, 3f, -1f, 2, 2, 1);
    cube(b, 10, 0, 1f, 5f, -1f, 2, 1, 1);
    cube(b, 10, 0, -3f, 5f, -1f, 2, 1, 1);
    cube(b, 16, 0, -1f, 5f, -1.4f, 2, 2, 1);
    cube(b, 16, 0, 2f, 6f, -2f, 2, 2, 1);
    cube(b, 16, 0, -4f, 6f, -2f, 2, 2, 1);
    cube(b, 22, 0, 2f, 8f, -2f, 1, 4, 1);
    cube(b, 22, 0, -3f, 8f, -2f, 1, 4, 1);
    cube(b, 26, 0, 1f, 11f, -2f, 1, 2, 1);
    cube(b, 26, 0, -2f, 11f, -2f, 1, 2, 1);
    cube(b, 30, 0, -1f, 12f, -2f, 2, 1, 1);
    cube(b, 36, 0, -1f, 7f, -2.7f, 2, 4, 1);
    cube(b, 42, 0, -0.75f, 7.25f, -2.9200000000000004f, 1, 1, 1);
    cube(b, 46, 0, 1f, 8f, -2.3f, 1, 2, 1);
    cube(b, 46, 0, -2f, 8f, -2.3f, 1, 2, 1);
   }
   case "supper" -> {
    cube(b, 0, 0, 5f, 0f, -1f, 1, 4, 1);
    cube(b, 0, 0, -6f, 0f, -1f, 1, 4, 1);
    cube(b, 4, 0, 3f, 3f, -1f, 2, 2, 1);
    cube(b, 4, 0, -5f, 3f, -1f, 2, 2, 1);
    cube(b, 10, 0, 1f, 5f, -1f, 2, 1, 1);
    cube(b, 10, 0, -3f, 5f, -1f, 2, 1, 1);
    cube(b, 16, 0, -1f, 5f, -1.4f, 2, 2, 1);
    cube(b, 22, 0, -3f, 7f, -2f, 6, 5, 2);
    cube(b, 38, 0, -2f, 12f, -2f, 4, 1, 1);
    cube(b, 48, 0, -2f, 13f, -2f, 2, 2, 1);
    cube(b, 54, 0, -1f, 6f, -2.3f, 3, 3, 1);
    cube(b, 0, 7, -2f, 9f, -2.4f, 2, 2, 1);
    cube(b, 6, 7, 1f, 11f, -2.5f, 1, 1, 1);
   }
   case "bane" -> {
    cube(b, 0, 0, 5f, 0f, -1f, 1, 4, 1);
    cube(b, 0, 0, -6f, 0f, -1f, 1, 4, 1);
    cube(b, 4, 0, 3f, 3f, -1f, 2, 2, 1);
    cube(b, 4, 0, -5f, 3f, -1f, 2, 2, 1);
    cube(b, 10, 0, 1f, 5f, -1f, 2, 1, 1);
    cube(b, 10, 0, -3f, 5f, -1f, 2, 1, 1);
    cube(b, 16, 0, -1f, 5f, -1.4f, 2, 2, 1);
    cube(b, 22, 0, -5f, 5f, -2f, 10, 2, 1);
    cube(b, 4, 0, 4f, 4f, -2.09f, 2, 2, 1);
    cube(b, 4, 0, -6f, 4f, -2.18f, 2, 2, 1);
    cube(b, 44, 0, 3f, 7f, -2f, 2, 3, 1);
    cube(b, 44, 0, -5f, 7f, -2f, 2, 3, 1);
    cube(b, 50, 0, 3f, 10f, -2f, 1, 2, 1);
    cube(b, 50, 0, -4f, 10f, -2f, 1, 2, 1);
    cube(b, 54, 0, -2f, 7f, -2f, 4, 4, 1);
    cube(b, 0, 5, -1.5f, 7.5f, -2.7f, 3, 3, 1);
    cube(b, 8, 5, -1.25f, 7.75f, -2.9200000000000004f, 1, 1, 1);
    cube(b, 12, 5, -0.5f, 10.5f, -2.6f, 1, 2, 1);
   }
   case "mandate" -> {
    cube(b, 0, 0, 5f, 0f, -1f, 1, 4, 1);
    cube(b, 0, 0, -6f, 0f, -1f, 1, 4, 1);
    cube(b, 4, 0, 3f, 3f, -1f, 2, 2, 1);
    cube(b, 4, 0, -5f, 3f, -1f, 2, 2, 1);
    cube(b, 10, 0, 1f, 5f, -1f, 2, 1, 1);
    cube(b, 10, 0, -3f, 5f, -1f, 2, 1, 1);
    cube(b, 16, 0, -1f, 5f, -1.4f, 2, 2, 1);
    cube(b, 22, 0, -5f, 8f, -2f, 10, 4, 2);
    cube(b, 46, 0, 4f, 6f, -2.5f, 2, 4, 1);
    cube(b, 46, 0, -6f, 6f, -2.5f, 2, 4, 1);
    cube(b, 16, 0, 2f, 9f, -2.6f, 2, 2, 1);
    cube(b, 16, 0, -4f, 9f, -2.6f, 2, 2, 1);
    cube(b, 52, 0, 5f, 4f, -2.1f, 1, 3, 1);
    cube(b, 52, 0, -6f, 4f, -2.1f, 1, 3, 1);
    cube(b, 56, 0, -1f, 4f, -3f, 2, 10, 1);
    cube(b, 0, 11, -3f, 7f, -3.09f, 6, 1, 1);
    cube(b, 14, 11, -1f, 9f, -3.8f, 2, 3, 1);
    cube(b, 20, 11, -0.75f, 9.25f, -4.02f, 1, 1, 1);
    cube(b, 24, 11, 3f, 12f, -2f, 1, 2, 1);
    cube(b, 24, 11, -4f, 12f, -2f, 1, 2, 1);
   }
   case "mirror" -> {
    cube(b, 0, 0, -8f, -8f, 0f, 16, 1, 1);
    cube(b, 34, 0, -6f, -10f, -1f, 6, 6, 1);
    cube(b, 48, 0, -5.5f, -9.5f, -1.6f, 5, 5, 1);
    cube(b, 0, 7, -5f, -9f, -1.9f, 2, 1, 1);
    cube(b, 6, 7, -4f, -7f, -2f, 3, 1, 1);
    cube(b, 14, 7, -1f, -5f, -1.69f, 2, 2, 1);
    cube(b, 14, 7, 0.3999999999999999f, -3.6f, -1.78f, 2, 2, 1);
    cube(b, 14, 7, 1.7999999999999998f, -2.2f, -1.87f, 2, 2, 1);
   }
   case "codex" -> {
    cube(b, 0, 0, -8f, 18f, -1f, 16, 2, 1);
    cube(b, 34, 0, -7f, 15f, -3f, 7, 9, 2);
    cube(b, 0, 11, -7.5f, 14.5f, -3.6f, 8, 10, 1);
    cube(b, 18, 11, -8f, 14.5f, -4.09f, 2, 10, 3);
    cube(b, 28, 11, -8f, 15f, -4.3f, 2, 1, 1);
    cube(b, 28, 11, -1.5f, 15f, -4f, 2, 1, 1);
    cube(b, 28, 11, -8f, 22f, -4.3f, 2, 1, 1);
    cube(b, 28, 11, -1.5f, 22f, -4f, 2, 1, 1);
    cube(b, 34, 11, -5f, 17f, -4f, 4, 4, 1);
    cube(b, 44, 11, -4f, 17.5f, -4.6f, 2, 3, 1);
    cube(b, 50, 11, -3.75f, 17.75f, -4.819999999999999f, 1, 1, 1);
    cube(b, 28, 11, -5f, 21f, -4f, 2, 1, 1);
   }
   case "drum" -> {
    cube(b, 0, 0, -8f, 18f, -1f, 16, 2, 1);
    cube(b, 34, 0, 0f, 17f, -5f, 7, 6, 4);
    cube(b, 0, 10, -0.5f, 16f, -5.5f, 8, 2, 5);
    cube(b, 26, 10, -0.5f, 23f, -5.5f, 8, 1, 5);
    cube(b, 52, 10, 0f, 18f, -5.4f, 1, 5, 1);
    cube(b, 52, 10, 3f, 18f, -5.4f, 1, 5, 1);
    cube(b, 52, 10, 6f, 18f, -5.4f, 1, 5, 1);
   }
   case "requiem" -> {
    cube(b, 0, 0, 2f, 13f, -2f, 7, 9, 2);
    cube(b, 18, 0, 2f, 13f, -2.4f, 1, 9, 1);
    cube(b, 22, 0, 2f, 13f, -2.8f, 2, 2, 1);
    cube(b, 22, 0, 7f, 13f, -2.8f, 2, 2, 1);
    cube(b, 22, 0, 2f, 20f, -2.8f, 2, 2, 1);
    cube(b, 22, 0, 7f, 20f, -2.8f, 2, 2, 1);
    cube(b, 28, 0, 4f, 15.5f, -3f, 4, 3, 1);
    cube(b, 38, 0, 5f, 18.5f, -3f, 2, 1, 1);
    cube(b, 44, 0, 4.4f, 17f, -3.4f, 1, 1, 1);
    cube(b, 44, 0, 6.5f, 17f, -3.4f, 1, 1, 1);
   }
   case "balance" -> {
    cube(b, 0, 0, -7f, 7f, -2f, 5, 4, 2);
    cube(b, 14, 0, -6f, 6f, -2f, 4, 1, 1);
    cube(b, 24, 0, -7f, 11f, -2f, 2, 2, 1);
    cube(b, 30, 0, -5f, 10f, -2.2f, 5, 4, 2);
    cube(b, 44, 0, -2f, 8f, -2.2f, 2, 2, 1);
    cube(b, 50, 0, -5f, 14f, -2.2f, 4, 1, 1);
    cube(b, 60, 0, -4f, 8f, -2.4f, 1, 1, 1);
    cube(b, 60, 0, -4f, 12f, -2.5f, 1, 1, 1);
   }
   case "prism" -> {
    cube(b, 0, 0, -7f, 7f, -2f, 5, 5, 2);
    cube(b, 14, 0, -6f, 5f, -2f, 3, 2, 1);
    cube(b, 22, 0, -6f, 7f, -2.4f, 3, 3, 1);
    cube(b, 30, 0, -6f, 10f, -2.4f, 3, 3, 1);
    cube(b, 38, 0, -5f, 13f, -2f, 1, 2, 1);
    cube(b, 42, 0, -6f, 6f, -2.8f, 1, 2, 1);
   }
   case "prison" -> {
    cube(b, 0, 0, 2f, 6f, -2f, 4, 6, 2);
    cube(b, 12, 0, 3f, 3f, -2.09f, 2, 10, 1);
    cube(b, 18, 0, 3.5f, 2f, -2.35f, 1, 6, 1);
    cube(b, 22, 0, 0f, 7f, -2f, 2, 4, 1);
    cube(b, 28, 0, 0.5f, 6f, -2.4f, 1, 4, 1);
    cube(b, 32, 0, 1f, 10f, -2.45f, 1, 2, 1);
    cube(b, 22, 0, 6f, 7f, -2f, 2, 4, 1);
    cube(b, 28, 0, 6.5f, 6f, -2.4f, 1, 4, 1);
    cube(b, 32, 0, 7f, 10f, -2.45f, 1, 2, 1);
    cube(b, 36, 0, 2.5f, 8f, -2.8f, 3, 5, 1);
    cube(b, 44, 0, 3.5f, 7f, -3f, 1, 7, 1);
    cube(b, 48, 0, 3.5f, 10f, -3.3f, 1, 2, 1);
   }
   case "ember" -> {
    cube(b, 0, 0, 1f, 7f, -2f, 3, 5, 2);
    cube(b, 10, 0, 2f, 5f, -2f, 1, 2, 1);
    cube(b, 14, 0, 1f, 9f, -2.3f, 3, 1, 1);
    cube(b, 22, 0, 2f, 12f, -2f, 1, 2, 1);
    cube(b, 26, 0, 4f, 7f, -2f, 3, 5, 2);
    cube(b, 36, 0, 5f, 5f, -2f, 1, 2, 1);
    cube(b, 40, 0, 4f, 9f, -2.3f, 3, 1, 1);
    cube(b, 48, 0, 5f, 12f, -2f, 1, 2, 1);
    cube(b, 52, 0, 3f, 7f, -2.6f, 2, 2, 1);
   }
   case "heart" -> {
    cube(b, 0, 0, -3f, 16f, -2f, 6, 4, 2);
    cube(b, 16, 0, 1f, 15f, -2.3f, 2, 2, 1);
    cube(b, 16, 0, -3f, 15f, -2.3f, 2, 2, 1);
    cube(b, 22, 0, -2f, 20f, -2f, 4, 1, 1);
    cube(b, 32, 0, 3f, 16f, -2f, 2, 4, 1);
    cube(b, 32, 0, -5f, 16f, -2f, 2, 4, 1);
    cube(b, 38, 0, 2f, 19f, -2.5f, 2, 2, 1);
    cube(b, 38, 0, -4f, 19f, -2.5f, 2, 2, 1);
    cube(b, 44, 0, -2f, 21f, -2.5f, 4, 1, 1);
   }
   case "flute" -> {
    cube(b, 0, 0, -7f, 18f, -2f, 2, 3, 2);
    cube(b, 8, 0, -6.5f, 19f, -2.3f, 1, 1, 1);
    cube(b, 0, 0, -6f, 16f, -2.09f, 2, 3, 2);
    cube(b, 8, 0, -5.5f, 17f, -2.3f, 1, 1, 1);
    cube(b, 0, 0, -5f, 14f, -2.18f, 2, 3, 2);
    cube(b, 8, 0, -4.5f, 15f, -2.3f, 1, 1, 1);
    cube(b, 0, 0, -4f, 12f, -2.27f, 2, 3, 2);
    cube(b, 8, 0, -3.5f, 13f, -2.3f, 1, 1, 1);
    cube(b, 12, 0, -3f, 15f, -2.4f, 2, 1, 1);
    cube(b, 18, 0, -2f, 16f, -2.2f, 1, 4, 1);
   }
   case "watch" -> {
    cube(b, 0, 0, 2f, 16f, -2f, 5, 4, 2);
    cube(b, 14, 0, 1f, 20f, -2f, 7, 1, 1);
    cube(b, 30, 0, 4f, 21f, -2f, 1, 1, 1);
    cube(b, 34, 0, 1f, 14f, -2.09f, 2, 3, 1);
    cube(b, 34, 0, 6f, 14f, -2.18f, 2, 3, 1);
    cube(b, 40, 0, 3f, 17f, -2.4f, 1, 2, 1);
   }
   case "barrage" -> {
    cube(b, 0, 0, -3f, 7f, -1.8f, 2, 2, 1);
    cube(b, 6, 0, -4f, 8.6f, -1.89f, 2, 2, 1);
    cube(b, 6, 0, -5f, 10.2f, -1.98f, 2, 2, 1);
    cube(b, 6, 0, -6f, 11.8f, -2.07f, 2, 2, 1);
    cube(b, 12, 0, -7f, 13.4f, -2.16f, 2, 2, 1);
    cube(b, 0, 0, -7f, 7f, -2.2f, 2, 2, 1);
    cube(b, 6, 0, -6f, 8.6f, -2.29f, 2, 2, 1);
    cube(b, 6, 0, -5f, 10.2f, -2.38f, 2, 2, 1);
    cube(b, 6, 0, -4f, 11.8f, -2.47f, 2, 2, 1);
    cube(b, 12, 0, -3f, 13.4f, -2.56f, 2, 2, 1);
    cube(b, 18, 0, -5f, 10f, -2.6f, 2, 2, 1);
   }
   case "wings" -> {
    cube(b, 0, 0, -1f, 0f, -0.88f, 3, 8, 4);
    cube(b, 14, 0, -1f, 3f, 2.65f, 4, 2, 1);
    cube(b, 24, 0, 1f, 2f, 0.02f, 9, 6, 3);
    cube(b, 0, 12, 6f, -1f, -0.24f, 7, 6, 3);
    cube(b, 20, 12, 10f, -4f, -0.44f, 6, 5, 3);
    cube(b, 38, 12, 14f, -7f, -0.68f, 3, 5, 3);
    cube(b, 50, 12, 15f, -6f, 2.3f, 2, 3, 1);
    cube(b, 0, 21, 12f, 2f, 0.24f, 3, 9, 2);
    cube(b, 10, 21, 8f, 4.7f, 0.38f, 3, 8, 2);
    cube(b, 0, 21, 4f, 7.5f, 0.48f, 3, 9, 2);
    cube(b, 20, 21, 2.5f, 11f, 0.6f, 2, 7, 2);
    cube(b, 28, 21, 0f, 3f, 3.1f, 2, 4, 1);
    cube(b, 34, 21, -1f, 4f, 3.25f, 5, 1, 1);
    cube(b, 46, 21, 7f, 1f, 2.7f, 4, 1, 1);
    cube(b, 0, 32, 3f, 4f, 2.98f, 4, 1, 1);
    cube(b, 10, 32, 5f, 7f, 2.4f, 1, 6, 1);
    cube(b, 14, 32, 9f, 5f, 2.32f, 1, 4, 1);
    cube(b, 18, 32, 13f, 3f, 2.19f, 1, 3, 1);
   }

  }
  mesh.m_171576_().m_171599_("piece",b,PartPose.f_171404_);
  return LayerDefinition.m_171565_(mesh,64,64).m_171564_();
 }
}

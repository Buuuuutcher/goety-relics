package goetyrelics;
import net.minecraft.client.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;


@Mod.EventBusSubscriber(modid="goetyrelics",value=Dist.CLIENT)
public final class CodexScreen extends AbstractContainerScreen<Codex.Page>{

 @Mod.EventBusSubscriber(modid="goetyrelics",bus=Mod.EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
 public static class Setup {
  @SubscribeEvent public static void setup(net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent e){
   e.enqueueWork(()->MenuScreens.m_96206_(Codex.type.get(),CodexScreen::new));
  }
 }
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
  if(e.phase!=TickEvent.Phase.END)return;
  var mc=Minecraft.m_91087_();var p=mc.f_91074_;if(p==null||mc.f_91080_!=null)return;
  if(p.f_19797_%8==0&&Fusion.active(p,"mirror")){
   var t=com.Polarice3.Goety.client.events.ClientEvents.target;
   Codex.channel.sendToServer(new Codex.Action(10,t==null?-1:t.m_19879_()));
  }
 }
 CodexScreen(Codex.Page menu,Inventory inv,Component title){
  super(menu,inv,title);f_97726_=232;f_97727_=206;
 }
 @Override protected void m_7286_(GuiGraphics g,float partial,int x,int y){
  int a=f_97735_,b=f_97736_;
  g.m_280509_(a,b,a+232,b+206,0xffa38754);
  g.m_280509_(a+1,b+1,a+231,b+205,0xff211a31);
  for(var slot:f_97732_.f_38839_){
   int u=a+slot.f_40220_,v=b+slot.f_40221_;
   g.m_280509_(u-1,v-1,u+16,v+16,0xff080918);
   g.m_280509_(u,v,u+16,v+16,0xff423953);
   if(slot.f_40219_<48&&com.Polarice3.Goety.utils.FocusReservation.isReserved(slot.m_7993_()))g.m_280509_(u,v+14,u+16,v+16,0xffffbd43);
  }
  for(int i=0;i<8;i++){
   int u=a+47+18*i,v=b+96,n=f_97732_.data.m_6413_(i);
   g.m_280509_(u-1,v-1,u+16,v+16,0xff63537b);
   if(n>0&&n<=48)g.m_280480_(f_97732_.m_38853_(n-1).m_7993_(),u,v);
   else g.m_280056_(f_96547_,String.valueOf(i+1),u+5,v+4,0xffdec999,false);
  }
 }
 @Override protected void m_280003_(GuiGraphics g,int x,int y){
  g.m_280056_(f_96547_,f_96539_.getString(),9,6,0xffffdfa1,false);
  g.m_280056_(f_96547_,"1–8  •  "+Component.m_237115_("gui.goetyrelics.assign").getString(),89,6,0xffbfe8eb,false);
  g.m_280056_(f_96547_,"< "+(1+f_97732_.data.m_6413_(8))+" >",10,100,0xffffca62,false);
 }
 @Override public boolean m_6375_(double x,double y,int button){
  int u=(int)x-f_97735_,v=(int)y-f_97736_;
  if(button==0&&v>=95&&v<113&&(u>=8&&u<43||u>=46&&u<190)){
   f_96541_.f_91072_.m_105208_(f_97732_.f_38840_,u<43?0:1+(u-46)/18);return true;
  }
  return super.m_6375_(x,y,button);
 }
 @Override public void m_88315_(GuiGraphics g,int x,int y,float partial){
  m_280273_(g);super.m_88315_(g,x,y,partial);m_280072_(g,x,y);
 }
}

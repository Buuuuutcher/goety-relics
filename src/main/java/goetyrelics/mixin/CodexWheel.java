package goetyrelics.mixin;

import com.Polarice3.Goety.client.gui.screen.inventory.FocusRadialMenuScreen;
import com.Polarice3.Goety.client.gui.radial.GenericRadialMenu;
import com.Polarice3.Goety.utils.WandUtil;
import com.Polarice3.Goety.utils.FocusReservation.*;
import com.Polarice3.Goety.utils.TotemFinder;
import goetyrelics.Codex;
import goetyrelics.Fusion;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import java.util.*;

@Mixin(value=FocusRadialMenuScreen.class,remap=false)
abstract class CodexWheel extends Screen {
 protected CodexWheel(Component title){super(title);}
 @Shadow private boolean needsRecheckStacks;
 @Shadow @Final private GenericRadialMenu menu;
 @Unique private int goetyrelics$tab=-1;

 @Unique private ItemStack goetyrelics$book(Player p){
  var book=Fusion.worn(p,"codex");
  return !book.m_41619_()&&TotemFinder.findBag(p)==book?book:ItemStack.f_41583_;
 }

 // Awaken owns collectFocuses. Consume the resulting list without collecting it again.
 @Redirect(method="m_88315_",at=@At(value="INVOKE",target="Ljava/util/List;iterator()Ljava/util/Iterator;",ordinal=0),require=1)
 private Iterator<FocusSlot> goetyrelics$choices(List<FocusSlot> all){
  Player p=Minecraft.m_91087_().f_91074_;
  return goetyrelics$filter(p,all).iterator();
 }

 @Unique private List<FocusSlot> goetyrelics$filter(Player p,List<FocusSlot> all){
  var book=goetyrelics$book(p);
  if(book.m_41619_()){goetyrelics$tab=-1;return all;}
  // Tome slots also use Source.BAG but belong to the wand, not the Codex.
  // Match subclasses without linking the optional add-on.
  for(Class<?> type=WandUtil.findWand(p).m_41720_().getClass();type!=null;type=type.getSuperclass()){
   if(type.getName().equals("com.k1sak1.goetyawaken.common.items.magic.LichTome")){
    goetyrelics$tab=-1;
    return all;
   }
  }
  var tag=book.m_41783_();
  boolean initial=goetyrelics$tab<0;
  if(initial)goetyrelics$tab=tag==null||tag.m_128471_("WheelAll")?0:1+Math.floorMod(tag.m_128451_("Group"),3);
  if(goetyrelics$tab==0)return all;
  List<FocusSlot> group=new ArrayList<>(8);
  if(tag!=null)for(int i=0;i<8;i++){
   int index=tag.m_128451_("Shortcut"+((goetyrelics$tab-1)*8+i))-1;
   if(index<0||index>=48)continue;
   for(var f:all)if(f.source()==Source.BAG&&f.slot()==index&&!group.contains(f)){group.add(f);break;}
  }
  if(initial&&group.isEmpty()){goetyrelics$tab=0;return all;}
  return group;
 }
 @Unique private int goetyrelics$top(){return Math.max(2,f_96544_/2-(int)Math.ceil(menu.baseRadius*2)-25);}
 @Unique private int goetyrelics$hit(double x,double y){
  double dx=x-(f_96543_/2-80),dy=y-goetyrelics$top();
  return dx>=0&&dx<160&&dx%40<38&&dy>=0&&dy<17?(int)dx/40:-1;
 }
 @Inject(method="m_6348_",at=@At("HEAD"),cancellable=true,require=1)
 private void goetyrelics$release(double x,double y,int button,CallbackInfoReturnable<Boolean> ci){
  if(goetyrelics$tab<0||button!=0||!menu.isReady())return;
  int tab=goetyrelics$hit(x,y);
  if(tab<0||goetyrelics$book(Minecraft.m_91087_().f_91074_).m_41619_())return;
  ci.setReturnValue(true);
  menu.setHovered(-1);
  goetyrelics$tab=tab;
  needsRecheckStacks=true;
  Codex.selectTab(tab);
 }
 @Inject(method="m_88315_",at=@At("TAIL"),require=1)
 private void goetyrelics$draw(GuiGraphics g,int x,int y,float partial,CallbackInfo ci){
  if(goetyrelics$tab<0||!menu.isReady())return;
  int top=goetyrelics$top(),hover=goetyrelics$hit(x,y);
  for(int i=0;i<4;i++){
   int left=f_96543_/2-80+40*i;
   boolean selected=i==goetyrelics$tab;
   int color=selected?0xffffd381:i==hover?0xffb2f5ff:0xffd1d8ec;
   g.m_280509_(left,top,left+38,top+17,selected?0xffc19954:i==hover?0xff77cddd:0xaa535676);
   g.m_280509_(left+1,top+1,left+37,top+16,selected?0xee382c48:i==hover?0xee253955:0xd016152a);
   String label=Component.m_237115_("gui.goetyrelics.tab."+i).getString();
   g.m_280056_(f_96547_,label,left+19-f_96547_.m_92895_(label)/2,top+5,color,true);
  }
  if(menu.getVisibleItemCount()==0){
   String hint=Component.m_237115_("gui.goetyrelics.empty").getString();
   g.m_280056_(f_96547_,hint,(f_96543_-f_96547_.m_92895_(hint))/2,f_96544_/2+24,0xffffdf99,true);
  }
 }
}

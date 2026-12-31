package goetyrelics;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import top.theillusivec4.curios.api.*;
import com.Polarice3.Goety.common.items.curios.TargetingMonocleItem;

public final class Fusion extends Seven {
 Fusion(String k){super(k);}
 static class LadderFactory {static Item create(){return new Bane();}}
 static Item create(String k){
  return switch(k){
   case "mirror"->new Mirror();
   case "codex"->new Codex();
   case "requiem","balance"->Legacy.create(k);
   case "bane"->LadderFactory.create();
   default->new Fusion(k);
  };
 }
 public static Item lookup(String key){return ForgeRegistries.ITEMS.getValue(new ResourceLocation(ItemIds.itemId(key)));}
 public static String id(ItemStack s){return String.valueOf(ForgeRegistries.ITEMS.getKey(s.m_41720_()));}
 public static boolean isRequiem(ItemStack stack){
  return Rules.enabled("requiem")&&stack.m_41720_()==GoetyRelics.items.get("requiem");
 }
 public static ItemStack worn(LivingEntity p,String k){
  Item i=GoetyRelics.items.get(k);
  if(i==null||p==null||!Rules.enabled(k))return ItemStack.f_41583_;
  return CuriosApi.getCuriosInventory(p).resolve().flatMap(h->h.findFirstCurio(i)).map(SlotResult::stack).orElse(ItemStack.f_41583_);
 }
 public static boolean active(LivingEntity p,String k){return !worn(p,k).m_41619_();}
 static boolean deny(LivingEntity wearer, ItemStack incoming) {
  var conflicts = FusionRules.conflicts(ItemIds.fusionId(id(incoming)));
  if (conflicts.isEmpty()) return false;
  return CuriosApi.getCuriosInventory(wearer)
    .map(inv -> inv.isEquipped(other -> other != incoming && !Rules.blocked(other) && conflicts.contains(ItemIds.fusionId(id(other)))))
    .orElse(false);
 }
 static void tip(String k,ItemStack stack,List<Component> lines){
  int count=switch(k){case "wings"->4;case "requiem","bane"->5;case "balance"->8;case "prison"->7;default->3;};
  int first=switch(k){
   case "requiem"->4;
   case "balance","prison"->3;
   case "bane"->2;
   default->0;
  };
  for(int i=first;i<count;i++)lines.add(Tips.text("tip.goetyrelics."+k+"."+i));
  if(k.equals("balance")&&net.minecraftforge.fml.ModList.get().isLoaded("goetyawaken"))lines.add(Tips.text("tip.goetyrelics.balance.summon"));
  var data=stack.m_41783_()==null?new net.minecraft.nbt.CompoundTag():stack.m_41783_();
  if(k.equals("avarice"))lines.add(Tips.text(data.m_128471_("KeepGear")?"tip.goetyrelics.filter.off":"tip.goetyrelics.filter.on"));
  if(k.equals("supper"))lines.add(Tips.text("tip.goetyrelics.flesh",data.m_128451_("Flesh")));
  if(k.equals("requiem"))lines.add(Tips.text("tip.goetyrelics.reserve",String.format(Locale.ROOT,"%.1f",data.m_128457_("Reserve"))));
 }
 @Override public void m_7373_(ItemStack stack,Level level,List<Component> lines,TooltipFlag flag){
  if(k.equals("prison")||k.equals("wings")||k.equals("avarice"))FusionStyle.parts(k,stack,level,lines,flag);
  tip(k,stack,lines);
 }
 @Override public boolean canApplyAtEnchantingTable(ItemStack s,net.minecraft.world.item.enchantment.Enchantment ench){
  return k.equals("avarice")?ench==com.Polarice3.Goety.common.enchantments.ModEnchantments.WANTING.get():super.canApplyAtEnchantingTable(s,ench);
 }
 @Override public InteractionResultHolder<ItemStack> m_7203_(Level l,Player p,InteractionHand h){
  var item=p.m_21120_(h);
  if(!Rules.enabled(k)||!k.equals("avarice")||!p.m_6144_())return super.m_7203_(l,p,h);
  if(!l.m_5776_()){
   var tag=item.m_41784_();boolean keep=!tag.m_128471_("KeepGear");tag.m_128379_("KeepGear",keep);
   p.m_5661_(Component.m_237115_(keep?"message.goetyrelics.keep":"message.goetyrelics.convert"),true);
  }
  return InteractionResultHolder.m_19092_(item,l.m_5776_());
 }
 @Override public void curioTick(SlotContext ctx,ItemStack stack){
  if(Rules.enabled(k)&&ctx.entity() instanceof net.minecraft.server.level.ServerPlayer p) Powers.tick(k,p,stack);
 }
 static final class Mirror extends TargetingMonocleItem {
  @Override public Rarity m_41460_(ItemStack s){return FusionStyle.rarity(this,super.m_41460_(s));}
  @Override public void m_7373_(ItemStack stack,Level l,List<Component> lines,TooltipFlag f){FusionStyle.parts("mirror",stack,l,lines,f);tip("mirror",stack,lines);}
  @Override public void curioTick(SlotContext ctx,ItemStack stack){
   if(Rules.enabled("mirror")&&ctx.entity() instanceof net.minecraft.server.level.ServerPlayer p)Powers.tick("mirror",p,stack);
  }
 }
}

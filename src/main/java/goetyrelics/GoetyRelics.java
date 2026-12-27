package goetyrelics;
import java.util.*;

import com.google.common.collect.Multimap;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.MinecraftForge;
import top.theillusivec4.curios.api.event.CurioEquipEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;

@Mod("goetyrelics")
public class GoetyRelics {

 static final Map<String,Item> items=new LinkedHashMap<>();
 private static java.util.function.Supplier<Item> factory(String key){
  return ()->items.computeIfAbsent(key,name->switch(name){
   case "fault"->new Relic("地卜施法时间减半。原力可使目标窒息，射岩牵引加快。");
   case "caldera"->new Relic("地卜施法时间减半，原力窒息目标，射岩牵引加快。","强化自己与仆从的尖牙法术。");
   case "muster","legion"->new Relic();
   case "barrage"->new Relic("潜行施放箭雨或暴雪，弹射物从身前发出。","发射箭矢时有 25% 概率射出爆裂箭。");
   case "watch"->new Relic("灾厄猎杀来临时发出警报，威慑苦力怕和幻翼。");
   case "skip"->new RippleShoes("在流体表面奔跑，提升跳跃，撞击时反弹并减伤。","法术弹射 +3，史莱姆仆从跳得更高并免疫摔落伤害。");
   case "veil","bell"->new Glove();
   case "ghost_ring","claw","grasp","eclipse"->new Pursuit(name);

   case "drum"->new Seven(name,"24 格内随行仆从集火最后命中的目标 5 秒。","直属仆从对标记目标伤害 +15%，持续 5 秒。");
   case "pact"->new Seven(name,"濒死时献祭 12 格内一名由聚晶召唤的未命名仆从，仪式仆从除外。","恢复至 30% 生命，冷却 120 秒。");
   case "flute"->new Seven(name,"主手空置，潜行仰望 1 秒，召回 32 格内的随行仆从。","清除当前攻击目标，冷却 20 秒。");
   case "prism"->new Seven(name,"8 秒内切换施法学派，每层法术强效 +1、法术伤害 +10%。","最多 3 层，持续 8 秒。","无学派法术按不同法术区分。重复同学派只刷新切换窗口。","增伤适用于自身的法术、魔法与元素伤害。");
   case "ember"->new Seven(name,"火系攻击点燃 5 秒，霜冻命中燃烧目标时引爆蒸汽。","对目标和 3 格内敌人额外造成触发伤害的 25%，冷却 2 秒。");
   case "heart"->new Seven(name,"食用饱食度 ≥8 的不同料理，丰饶至多 4 层。","普通料理持续 5 分钟，诡厄乐事料理持续 10 分钟。","每层每 5 秒恢复 0.5 生命，灵魂能量获取 +5%。");
   case "reins"->new Seven(name,"骑乘任意生物时，坐骑获得速度 I、抗性提升 I。","坐骑受伤时每 5 秒消耗 1 点灵魂能量，为其恢复 2 点生命。");
   case "mandate"->new Mandate();
   default->Fusion.create(name);
  });
 }
 static void equip(CurioEquipEvent event) {
  if (Fusion.deny(event.getSlotContext().entity(), event.getStack())) event.setResult(Event.Result.DENY);
 }
 static class Relic extends Item implements ICurioItem{
  @Override public Rarity m_41460_(ItemStack stack){return FusionStyle.rarity(this,super.m_41460_(stack));}
  @Override public Multimap<Attribute,AttributeModifier> getAttributeModifiers(SlotContext ctx,UUID slot,ItemStack stack){
   if(this==items.get("legion")||this==items.get("mandate"))return Recruitment.modifiers(slot);
   return ICurioItem.super.getAttributeModifiers(ctx,slot,stack);
  }
  final String[] lines;
  Relic(String... tooltip){super(new Item.Properties().m_41487_(1));lines=tooltip;}
  @Override public void m_7373_(ItemStack s,Level l,List<Component> text,TooltipFlag flag){
   FusionStyle.inheritedTooltip(s,l,text,flag,lines);
  }
 }

 static final class RippleShoes extends Relic {
  private static final ResourceLocation RIBBON = new ResourceLocation("goetyawaken", "jelly_ribbon");
  RippleShoes(String... lines) { super(lines); }

  private ICurioItem ribbon() {
   return ForgeRegistries.ITEMS.getValue(RIBBON) instanceof ICurioItem item ? item : null;
  }
  @Override public List<Component> getAttributesTooltip(List<Component> lines, ItemStack stack) {
   var item = ribbon();
   return item == null ? super.getAttributesTooltip(lines, stack) : item.getAttributesTooltip(lines, stack);
  }
  @Override public void curioTick(SlotContext context, ItemStack stack) {
   var item = ribbon();
   if (item != null) item.curioTick(context, stack);
  }
  @Override public Multimap<Attribute, AttributeModifier> getAttributeModifiers(SlotContext context, UUID id, ItemStack stack) {
   var item = ribbon();
   return item == null ? super.getAttributeModifiers(context, id, stack) : item.getAttributeModifiers(context, id, stack);
  }
 }
 static void creative(net.minecraftforge.event.BuildCreativeModeTabContentsEvent event){

  if(event.getTabKey().equals(CreativeModeTabs.f_256797_))for(Item i:items.values())event.accept(()->i);
 }
 public GoetyRelics(){
  var bus=FMLJavaModLoadingContext.get().getModEventBus();
  var tabs=DeferredRegister.create(net.minecraft.core.registries.Registries.f_279569_,"goetyrelics");
  tabs.register("main",()->CreativeModeTab.builder()
    .m_257941_(Component.m_237115_("itemGroup.goetyrelics"))
    .m_257737_(()->new ItemStack(items.get("mandate")))
    .m_257501_((params,out)->{
     for(String key:List.of(
       "muster","legion","drum","mandate","flute","pact","requiem","reins",
       "prism","balance","ember","prison","fault","caldera","bane","barrage",
       "ghost_ring","claw","bell","grasp","veil","eclipse","avarice","codex","mirror","watch","heart","supper","skip","wings")){
      Item item=items.get(key);
      if(item!=null)out.m_246326_(item);
     }
    })
    .m_257652_());
  tabs.register(bus);

  MinecraftForge.EVENT_BUS.addListener(GoetyRelics::equip);
  var registry=DeferredRegister.create(ForgeRegistries.ITEMS,"goetyrelics");
  for(String k:Content.enabled())registry.register(k,factory(k));
  registry.register(bus);
  Mandate.register(bus);
  RelicEffects.register(bus);
  Pursuit.register(bus);Seven.init();Powers.init();Codex.init(bus);bus.addListener(GoetyRelics::creative);
 }
 static final class Glove extends Relic {}

 private static boolean matchesProvider(ItemStack stack, Set<String> providers) {
  var id = ForgeRegistries.ITEMS.getKey(stack.m_41720_());
  return id != null && id.m_135827_().equals("goetyrelics") && providers.contains(id.m_135815_());
 }

 public static boolean supplies(net.minecraft.world.entity.LivingEntity wearer, Item requested) {
  if (wearer == null || requested == null || items.isEmpty()) return false;
  ResourceLocation id = ForgeRegistries.ITEMS.getKey(requested);
  if (id == null || id.m_135827_().equals("goetyrelics")) return false;
  var providers = FusionRules.providers(id.toString());
  if (providers.isEmpty()) return false;
  return CuriosApi.getCuriosInventory(wearer)
    .map(inv -> inv.isEquipped(stack -> matchesProvider(stack, providers)))
    .orElse(false);
 }
}

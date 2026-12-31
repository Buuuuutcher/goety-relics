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
   case "fault"->new Relic("tip.goetyrelics.fault.0");
   case "caldera"->new Relic("tip.goetyrelics.caldera.0","tip.goetyrelics.caldera.1");
   case "muster","legion"->new Relic();
   case "barrage"->new Relic("tip.goetyrelics.barrage.0","tip.goetyrelics.barrage.1");
   case "watch"->new Relic("tip.goetyrelics.watch.0");
   case "skip"->new RippleShoes("tip.goetyrelics.skip.0","tip.goetyrelics.skip.1");
   case "veil","bell"->new Glove();
   case "ghost_ring","claw","grasp","eclipse"->new Pursuit(name);

   case "drum"->new Seven(name,"tip.goetyrelics.drum.0","tip.goetyrelics.drum.1");
   case "pact"->new Seven(name,"tip.goetyrelics.pact.0","tip.goetyrelics.pact.1");
   case "flute"->new Seven(name,"tip.goetyrelics.flute.0","tip.goetyrelics.flute.1");
   case "astral_crown","astral_robe"->new AstralRegalia(name);
   case "prism"->new Seven(name,"tip.goetyrelics.prism.0","tip.goetyrelics.prism.1","tip.goetyrelics.prism.2","tip.goetyrelics.prism.3");
   case "ember"->new Seven(name,"tip.goetyrelics.ember.0","tip.goetyrelics.ember.1");
   case "heart"->new Seven(name,"tip.goetyrelics.heart.0","tip.goetyrelics.heart.1","tip.goetyrelics.heart.2");
   case "reins"->new Seven(name,"tip.goetyrelics.reins.0","tip.goetyrelics.reins.1");
   case "mandate"->new Mandate();
   default->Fusion.create(name);
  });
 }
 static void equip(CurioEquipEvent event) {
  if (Rules.blocked(event.getStack()) || Fusion.deny(event.getSlotContext().entity(), event.getStack())) event.setResult(Event.Result.DENY);
 }
 static class Relic extends Item implements ICurioItem{
  @Override public Rarity m_41460_(ItemStack stack){return FusionStyle.rarity(this,super.m_41460_(stack));}
  @Override public Multimap<Attribute,AttributeModifier> getAttributeModifiers(SlotContext ctx,UUID slot,ItemStack stack){
   if(Rules.blocked(stack))return com.google.common.collect.ImmutableMultimap.of();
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
   if(!Rules.enabled("skip"))return;
   var item = ribbon();
   if (item != null) item.curioTick(context, stack);
  }
  @Override public Multimap<Attribute, AttributeModifier> getAttributeModifiers(SlotContext context, UUID id, ItemStack stack) {
   var item = ribbon();
   if(!Rules.enabled("skip"))return com.google.common.collect.ImmutableMultimap.of();
   return item == null ? super.getAttributeModifiers(context, id, stack) : item.getAttributeModifiers(context, id, stack);
  }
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
       "astral_crown","astral_robe","prism","balance","ember","prison","fault","caldera","bane","barrage",
       "ghost_ring","claw","bell","grasp","veil","eclipse","avarice","codex","mirror","watch","heart","supper","skip","wings")){
      Item item=items.get(key);
      if(item!=null)out.m_246326_(item);
     }
    })
    .m_257652_());
  tabs.register(bus);

  MinecraftForge.EVENT_BUS.addListener(GoetyRelics::equip);
  MinecraftForge.EVENT_BUS.addListener(GoetyRelics::remapItems);
  var registry=DeferredRegister.create(ForgeRegistries.ITEMS,"goetyrelics");
  for(String k:Content.enabled())registry.register(ItemIds.path(k),factory(k));
  registry.register(bus);
  Mandate.register(bus);
  RelicEffects.register(bus);
  Pursuit.register(bus);Seven.init();Powers.init();Codex.init(bus);Rules.register(bus);
 }
 static final class Glove extends Relic {}

 private static void remapItems(MissingMappingsEvent event) {
  for (var mapping : event.getMappings(ForgeRegistries.Keys.ITEMS, "goetyrelics")) {
   // Only remap old paths whose optional dependencies are present.
   Item target = items.get(mapping.getKey().m_135815_());
   if (target != null) mapping.remap(target);
  }
 }

 private static boolean matchesProvider(ItemStack stack, Set<String> providers) {
  var id = ForgeRegistries.ITEMS.getKey(stack.m_41720_());
  if (id == null || !id.m_135827_().equals("goetyrelics")) return false;
  String key = ItemIds.key(id.m_135815_());
  return providers.contains(key) && Rules.enabled(key);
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

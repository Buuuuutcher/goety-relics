package goetyrelics;

import java.util.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

/** The equipped item owns its slot and attributes. Only ask components for their item lore. */
final class FusionStyle {
 private static final Map<Item,Rarity> inherited=new java.util.concurrent.ConcurrentHashMap<>();
 static Rarity rarity(Item item,Rarity own){
  var cached=inherited.get(item);
  if(cached==null){
   var registered=net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(item);
   if(registered==null)return own;
   String key=registered.m_135815_();
   if(FusionRules.parts(key).isEmpty())return own;
   cached=Rarity.COMMON;
   for(String id:FusionRules.parts(key)){
    var part=Fusion.lookup(id);
    if(part==null||part==Items.f_41852_||part==item)return own;
    var rank=new ItemStack(part).m_41791_();
    if(rank.ordinal()>cached.ordinal())cached=rank;
   }
   inherited.put(item,cached);
  }
  return cached.ordinal()>own.ordinal()?cached:own;
 }
 static Component accent(String text){
  return Component.m_237113_("§5"+text.replaceAll("([+−-]?[0-9]+(?:[.][0-9]+)?%?)","§6$1§5"));
 }
 static void source(String id,ItemStack fusion,Level world,List<Component> lines,TooltipFlag flag){
  var item=Fusion.lookup(id);
  if(item==null||item==fusion.m_41720_())return;
  // Revelation renders its text via Ending Library's slot section. Reuse
  // the styled language entry without replacing the fusion's own slot.
  if(id.equals("goety_revelation:ice_charm")||id.equals("goety_revelation:gold_feather")){
   lines.add(Component.m_237115_("item."+id.replace(':','.')+".real_desc0"));
   return;
  }
  var view=new ItemStack(item);
  if(fusion.m_41783_()!=null&&(id.equals("goety:targeting_monocle")||id.equals("goety:ring_of_want")))
   view.m_41751_(fusion.m_41783_().m_6426_());
  var nativeLines=new ArrayList<Component>();
  item.m_7373_(view,world,nativeLines,flag);
  for(var line:nativeLines)if(!lines.contains(line))lines.add(line);
  if(id.equals("goety:frost_crown")&&nativeLines.isEmpty()){
   lines.add(Component.m_237115_("info.goety.frost_crown").m_130940_(net.minecraft.ChatFormatting.DARK_PURPLE));
   lines.add(Component.m_237115_("info.goety.frost_crown_cast").m_130940_(net.minecraft.ChatFormatting.BLUE));
  }
 }
 static void parts(String key,ItemStack s,Level l,List<Component> lines,TooltipFlag f){
  for(var id:FusionRules.parts(key))source(id,s,l,lines,f);
 }
 static String key(ItemStack s){return net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(s.m_41720_()).m_135815_();}
 static void armyTooltip(String k,List<Component> lines){
  lines.add(Component.m_237115_("tip.goetyrelics.recruit.armor"));
  int rank="mandate".equals(k)?Mustering.MANDATE:"legion".equals(k)?Mustering.STANDARD:Mustering.SIGNET;
  lines.add(Component.m_237110_("tip.goetyrelics.recruit.diamond",Mustering.diamond(rank)+"%"));
  lines.add(Component.m_237110_("tip.goetyrelics.recruit.weapon",Mustering.weapon(rank)+"%"));
  if(rank>=Mustering.STANDARD)lines.add(Component.m_237115_("tip.goetyrelics.recruit.enchant."+k));
  lines.add(Component.m_237115_("tip.goetyrelics.recruit.xp"));
  if("legion".equals(k))lines.add(Component.m_237115_("tip.goetyrelics.recruit.kill"));
  if(!"muster".equals(k)&&Recruitment.hasReduction())lines.add(Component.m_237115_("tip.goetyrelics.recruit.invul"));
 }
 static void inheritedTooltip(ItemStack s,Level l,List<Component> lines,TooltipFlag f,String[] fallback){
  String k=key(s);
  if(k.equals("muster")||k.equals("legion")){armyTooltip(k,lines);return;}
  int start=lines.size();
  parts(k,s,l,lines,f);
  if(start==lines.size()){
   for(String line:fallback)lines.add(accent(line));
   return;
  }
  if(k.equals("watch"))lines.add(accent("威慑苦力怕和幻翼。"));
  if(k.equals("fault")&&net.minecraftforge.fml.ModList.get().isLoaded("goetyawaken"))
   lines.add(Component.m_237115_("info.goetyawaken.ring_of_force").m_130940_(net.minecraft.ChatFormatting.BLUE));
 }
}

package goetyrelics;
import java.util.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.server.level.ServerPlayer;
import com.google.common.collect.*;
import top.theillusivec4.curios.api.SlotContext;
import com.mc_xiaoming.GoetyLadder.common.items.curios.charm.*;
final class Bane extends illIllCharm {
  @Override public Rarity m_41460_(ItemStack s){return FusionStyle.rarity(this,super.m_41460_(s));}
 private IllCharm chain(){return (IllCharm)Fusion.lookup("goety_ladder:ill_charm");}
 public List<Item> getProvidedFocusItems(ItemStack s){
  if(!Rules.enabled("bane"))return List.of();
  var all=new ArrayList<>(super.getProvidedFocusItems(s));all.addAll(chain().getProvidedFocusItems(s));return all;
 }
 public Multimap<Attribute,AttributeModifier> getAttributeModifiers(SlotContext c,UUID u,ItemStack s){
  if(!Rules.enabled("bane"))return com.google.common.collect.ImmutableMultimap.of();
  Multimap<Attribute,AttributeModifier> all=ArrayListMultimap.create(super.getAttributeModifiers(c,u,s));
  all.putAll(chain().getAttributeModifiers(c,UUID.nameUUIDFromBytes(("goetyrelics/chain/"+u).getBytes(java.nio.charset.StandardCharsets.UTF_8)),s));return all;
 }
 @Override public void m_6883_(ItemStack s,Level l,Entity e,int slot,boolean main){}
 @Override public void curioTick(SlotContext c,ItemStack s){
  if(!Rules.enabled("bane")||!(c.entity() instanceof ServerPlayer p))return;
  Level l=p.m_9236_();
  super.m_6883_(s,l,p,0,false);
  chain().m_6883_(s,l,p,0,false);
  int before=p.m_21220_().size();
  Fusion.lookup("goety_ladder:clear_charm").m_6883_(s,l,p,0,false);
  if(before>p.m_21220_().size())Powers.cleanse(p);
 }
 @Override public void m_7373_(ItemStack s,Level l,List<Component> t,TooltipFlag f){
  FusionStyle.parts("bane",s,l,t,f);
  Fusion.tip("bane",s,t);
 }
}

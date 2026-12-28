package goetyrelics;
import com.qoocies.goeticlegacy.common.item.curios.jade.ConfluentJadeItem;
import com.qoocies.goeticlegacy.common.item.curios.scroll.*;
import com.qoocies.goeticlegacy.common.servant.effect.*;
import com.qoocies.goeticlegacy.common.item.effect.ItemEffectContext;
import com.google.common.collect.Multimap;
import java.util.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

final class Legacy {
 static boolean necromancy(net.minecraft.world.entity.LivingEntity pet){
  return ServantSchool.resolve(pet).contains(ServantSchool.NECROMANCY);
 }
 static net.minecraft.server.level.ServerPlayer spellCaster(net.minecraftforge.event.entity.living.LivingHurtEvent event){
  var hit=com.qoocies.goeticlegacy.common.spell.damage.SpellDamageAttribution.resolve(event);
  return hit!=null&&hit.caster() instanceof net.minecraft.server.level.ServerPlayer p?p:null;
 }
 static net.minecraft.server.level.ServerPlayer servantMaster(net.minecraft.world.damagesource.DamageSource src){
  var hit=ServantAttackAttribution.from(src);
  return hit!=null&&hit.owner() instanceof net.minecraft.server.level.ServerPlayer p?p:null;
 }
 static Item create(String k){return k.equals("balance")?new Balance():new Requiem();}
 static final class Balance extends ConfluentJadeItem {
  @Override public Rarity m_41460_(ItemStack s){return FusionStyle.rarity(this,super.m_41460_(s));}
  @Override public Multimap<Attribute,AttributeModifier> getAttributeModifiers(SlotContext c,UUID u,ItemStack s){
   if(!Rules.enabled("balance"))return com.google.common.collect.ImmutableMultimap.of();
   return ((ICurioItem)Fusion.lookup("goeticlegacy:jade_amulet")).getAttributeModifiers(c,u,s);
  }
  @Override public void m_7373_(ItemStack s,Level l,List<Component> t,TooltipFlag f){super.m_7373_(s,l,t,f);FusionStyle.source("goetyrelics:prism",s,l,t,f);Fusion.tip("balance",s,t);}
 }
 static final class Requiem extends Item implements SchoolAccessoryEffectProvider{
  Requiem(){super(new Properties().m_41487_(1).m_41497_(Rarity.EPIC));}
  @Override public Rarity m_41460_(ItemStack s){return FusionStyle.rarity(this,super.m_41460_(s));}
  @Override public boolean m_5812_(ItemStack s){return KnotScrollItem.pursuitEnabled(s)||super.m_5812_(s);}
  @Override public List<Component> getAttributesTooltip(List<Component> t,ItemStack s){
   var cfg=com.qoocies.goeticlegacy.Config.SCROLLS;
   double amount=com.qoocies.goeticlegacy.Config.read(cfg.knotSpellDamage)+com.qoocies.goeticlegacy.Config.read(cfg.namelessSpellDamage);
   var out=com.qoocies.goeticlegacy.common.item.curios.tooltip.CurioEffectTooltip.spellDamage(t,s,"necromancy",amount);
   return SchoolAccessoryEffectProvider.super.getAttributesTooltip(out,s);
  }
  private NamelessScrollItem original(){return (NamelessScrollItem)Fusion.lookup("goeticlegacy:nameless_scrow");}
  public List<ServantSchoolEffect> servantSchoolEffects(ItemStack s){return Rules.enabled("requiem")?original().servantSchoolEffects(s):List.of();}
  public List<ServantSchoolEffect> servantSchoolEffects(ItemEffectContext c){
   if(!Rules.enabled("requiem"))return List.of();
   var effects=original().servantSchoolEffects(c.stack());
   if(!c.correctionEnabled(NamelessScrollItem.CORRECTION))return effects;
   var cfg=com.qoocies.goeticlegacy.Config.SCROLLS;
   return effects.stream().map(effect->new ServantSchoolEffect(effect.source(),effect.schools(),effect.kind(),
    switch(effect.kind()){
     case DAMAGE -> com.qoocies.goeticlegacy.Config.read(cfg.namelessCorrectedServantDamage);
     case RESISTANCE -> com.qoocies.goeticlegacy.Config.read(cfg.namelessCorrectedServantResistance);
     default -> effect.amount();
    })).toList();
  }
  public InteractionResultHolder<ItemStack> m_7203_(Level l,Player p,InteractionHand h){
   if(!Rules.enabled("requiem"))return super.m_7203_(l,p,h);
   return Fusion.lookup("goeticlegacy:knot_scrow").m_7203_(l,p,h);
  }
  @Override public void curioTick(SlotContext c,ItemStack s){if(Rules.enabled("requiem")&&c.entity() instanceof net.minecraft.server.level.ServerPlayer p)Powers.share(p,s);}
  @Override public void onUnequip(SlotContext c,ItemStack to,ItemStack from){
   for(String id:List.of("knot_scrow","briar_scrow"))((ICurioItem)Fusion.lookup("goeticlegacy:"+id)).onUnequip(c,to,from);
  }
  @Override public void m_7373_(ItemStack s,Level l,List<Component> t,TooltipFlag f){
   var base=new ArrayList<Component>();
   for(String part:List.of("knot_scrow","briar_scrow","nameless_scrow"))
    com.qoocies.goeticlegacy.common.item.tooltip.BookScrollTooltipText.appendBase(part,base);
   for(var line:base){
    if(!KnotScrollItem.pursuitEnabled(s)&&line.m_214077_() instanceof net.minecraft.network.chat.contents.TranslatableContents lang&&lang.m_237508_().equals("tooltip.goeticlegacy.knot_scrow.default_1"))
     line=Component.m_237115_("tooltip.goeticlegacy.knot_scrow.pursuit_off");
    t.add(line);
   }
   Fusion.tip("requiem",s,t);
  }
 }
}

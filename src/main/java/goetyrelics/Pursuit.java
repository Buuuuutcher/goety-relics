package goetyrelics;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import java.util.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.*;
import net.minecraft.server.level.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.*;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.*;
import top.theillusivec4.curios.api.SlotContext;

public final class Pursuit extends GoetyRelics.Relic {
 private static final UUID REACH=UUID.fromString("6a27f3a3-a8e4-46bc-8c87-a3fe845520de");
 private static final ResourceKey<DamageType> TYPE=ResourceKey.m_135785_(Registries.f_268580_,new ResourceLocation("goetyrelics","pursuit"));
 private final String key;
 private final boolean harvest;
 Pursuit(String key){
  this.key=key;
  harvest=key.equals("grasp")||key.equals("eclipse");
 }
 @Override public Rarity m_41460_(ItemStack s){
  return FusionStyle.rarity(this,harvest?Rarity.EPIC:key.equals("claw")?Rarity.RARE:Rarity.UNCOMMON);
 }
 @Override public Multimap<Attribute,AttributeModifier> getAttributeModifiers(SlotContext slot,UUID id,ItemStack stack){
  if(!Rules.enabled(key))return ImmutableMultimap.of();
  double reach=harvest?2:key.equals("claw")?1.5:.75;
  return ImmutableMultimap.of(ForgeMod.ENTITY_REACH.get(),new AttributeModifier(REACH,"Ghost reach",reach,AttributeModifier.Operation.ADDITION));
 }
 @Override public void m_7373_(ItemStack s,Level l,List<Component> text,TooltipFlag f){
  if(key.equals("eclipse"))FusionStyle.source("goetyrelics:veil",s,l,text,f);
  if(harvest)FusionStyle.source("goetyrelics:bell",s,l,text,f);
  if(harvest||key.equals("claw"))text.add(Tips.text("info.goetyrelics."+(harvest?"grasp":"claw")));
  if(harvest||key.equals("claw"))text.add(Tips.text("info.goetyrelics.frames"));
  if(harvest)text.add(Tips.text("info.goetyrelics.harvest"));
 }
 static void register(IEventBus bus){
  PursuitHand.register(bus);
  var busForge=MinecraftForge.EVENT_BUS;
  busForge.addListener(EventPriority.HIGHEST,(AttackEntityEvent e)->attack(e.getEntity(),e.getTarget()));
  busForge.addListener(EventPriority.HIGHEST,(CriticalHitEvent e)->attack(e.getEntity(),e.getTarget()));
  busForge.addListener(EventPriority.LOWEST,Pursuit::hit);
  busForge.addListener((ServerStoppedEvent e)->hits.clear());
 }
 static boolean ghost(DamageSource s){return s.m_276093_(TYPE);}
 private static final TagKey<DamageType> PHYSICAL=Seven.tag("physical");
 private static final TagKey<DamageType> MAGIC=TagKey.m_203882_(Registries.f_268580_,new ResourceLocation("forge","is_magic"));
 private static final Map<ServerPlayer,HitChain> hits=new WeakHashMap<>();
 private static HitChain chain(ServerPlayer p){return hits.computeIfAbsent(p,ignored->new HitChain());}
 private static void attack(Player player,Entity target){
  if(player instanceof ServerPlayer p&&target instanceof LivingEntity)
   chain(p).attack(p.f_19797_,target.m_19879_());
 }
 private static boolean melee(Player player,LivingEntity victim,DamageSource s){
  if(!(player instanceof ServerPlayer p)||s.m_7639_()!=p||ghost(s))return false;
  var direct=s.m_7640_();
  if(direct instanceof Projectile||direct instanceof com.Polarice3.Goety.api.entities.ISpellEntity||
     (direct instanceof LivingEntity&&direct!=p)||s.m_269533_(DamageTypeTags.f_268524_)||
     s.m_269533_(DamageTypeTags.f_268415_)||s.m_276093_(DamageTypes.f_268440_))return false;
  if(direct==p&&(s.m_276093_(DamageTypes.f_268464_)||s.m_269533_(PHYSICAL)))return true;
  // Tool hooks can replace the damage type or route a swing through a proxy.
  var state=hits.get(p);
  if(state!=null&&state.aimedAt(p.f_19797_,victim.m_19879_()))return true;
  // Some mods damage directly without calling Player.attack. Limit that fallback
  // to custom, direct, non-spell sources within the wearer's actual melee reach.
  if(direct!=p||s.m_269533_(MAGIC)||s.m_269533_(Seven.ELEMENT)||
     s.m_269533_(DamageTypeTags.f_268745_)||s.m_269533_(DamageTypeTags.f_268725_))return false;
  return s.m_269150_().m_203543_().map(k->!k.m_135782_().m_135827_().equals("minecraft")).orElse(false)
    &&p.canReach(victim,0);
 }
 public static int reward(Player p,LivingEntity victim,DamageSource s,int souls){
  if(!Rules.allows(p,victim)||souls<=0||!(victim instanceof Enemy)||!(melee(p,victim,s)||(ghost(s)&&s.m_7639_()==p)))return souls;
  if(!Seven.has(p,"grasp")&&!Seven.has(p,"eclipse"))return souls;
  return (int)Math.min(Integer.MAX_VALUE,(3L*souls+1)/2);
 }
 @Override public void onUnequip(SlotContext c,ItemStack next,ItemStack stack){
  if(c.entity() instanceof ServerPlayer p&&!key.equals("ghost_ring"))hits.remove(p);
 }
 private static void hit(LivingDamageEvent e){
  var s=e.getSource();
  var t=e.getEntity();
  if(!(s.m_7639_() instanceof ServerPlayer p)||!(e.getAmount()>0)||!melee(p,t,s)||!Mandate.eligible(p,t))return;
  String key=Seven.has(p,"eclipse")?"eclipse":Seven.has(p,"grasp")?"grasp":Seven.has(p,"claw")?"claw":null;
  if(key==null)return;
  var item=(Pursuit)GoetyRelics.items.get(key);
  if(!chain(p).hit(p.f_19797_,t.m_19879_(),item.harvest?3:4,e.getAmount()>=t.m_21223_()))return;
  // Damage here already includes armor mitigation. Do not apply armor twice.
  float damage=Rules.damage(e.getAmount()*(item.harvest?.75f:.5f));
  if(damage>0)PursuitHand.launch(p,t,key,damage);
 }
 static void strike(PursuitHand hand,ServerPlayer p,LivingEntity t,float damage){
  var type=p.m_9236_().m_9598_().m_175515_(Registries.f_268580_).m_246971_(TYPE);
  if(t.m_6469_(new DamageSource(type,hand,p),damage))Feedback.HAND.trigger(p,t);
 }
}

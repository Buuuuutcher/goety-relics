package goetyrelics;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.*;

/** Mirror the server's actual bonuses without applying their damage a second time. */
final class RelicEffects {
 private static final DeferredRegister<MobEffect> TYPES=DeferredRegister.create(ForgeRegistries.MOB_EFFECTS,"goetyrelics");
 private static final List<String> ENABLED=Content.enabled();
 private static final RegistryObject<MobEffect>
  PRISM=type("prism","prismatic_flux",0x74DCF7),
  FEAST=type("heart","abundance",0xEFA43E),
  PET=type("balance","yin_command",0x5ED9B8),
  SPELL=type("balance","yang_magic",0xFFCC68),
  BANE=type("bane","bane_charge",0xE74687),
  HOVER=type("wings","star_hover",0xECA848),
  DRUM=type("drum","war_drum",0xD14E32),
  ICE=type("prison","frost_seal",0x6CCBFF);

 private static final class Icon extends MobEffect {
  Icon(boolean harmful,int color){super(harmful?MobEffectCategory.HARMFUL:MobEffectCategory.BENEFICIAL,color);}
 }
 private static RegistryObject<MobEffect> type(String item,String key,int color){
  if(!ENABLED.contains(item))return null;
  boolean harmful=item.equals("prison")||item.equals("drum");
  return TYPES.register(key,()->new Icon(harmful,color));
 }
 static void register(IEventBus bus){
  TYPES.register(bus);
  MinecraftForge.EVENT_BUS.addListener(RelicEffects::tick);
  MinecraftForge.EVENT_BUS.addListener(RelicEffects::joined);
 }

 // Cooldowns and stack expiry remain in the owning mechanics. A lower level or
 // shorter timer must replace the old instance, not queue a hidden fallback.
 private static void sync(LivingEntity target,RegistryObject<MobEffect> type,int level,int ticks){
  if(type==null)return;
  var effect=type.get();
  var current=target.m_21124_(effect);
  if(level<=0||ticks==0||ticks< -1){
   if(current!=null)target.m_21195_(effect);
   return;
  }
  if(current!=null){
   int left=current.m_19557_();
   if(current.m_19564_()==level-1&&(left==ticks||ticks>0&&left>0&&Math.abs(left-ticks)<=1))return;
   if(current.m_19564_()!=level-1||ticks!=-1&&(left==-1||left>ticks))target.m_21195_(effect);
  }
  target.m_7292_(new MobEffectInstance(effect,ticks,level-1,false,false,true));
 }
 static boolean hovering(LivingEntity t){return HOVER!=null&&t.m_21023_(HOVER.get());}
 static void ice(LivingEntity t,int ticks){sync(t,ICE,1,Math.max(0,ticks));}
 private static void joined(EntityJoinLevelEvent e){
  if(e.getLevel().m_5776_()||!(e.getEntity() instanceof LivingEntity t))return;
  if(t instanceof ServerPlayer){
   for(var type:TYPES.getEntries())if(t.m_21023_(type.get()))t.m_21195_(type.get());
  }else{
   if(t.m_21023_(DRUM.get()))t.m_21195_(DRUM.get());
   if(ICE!=null&&t.m_21023_(ICE.get()))t.m_21195_(ICE.get());
  }
 }
 private static final Map<LivingEntity,Integer> marks=new WeakHashMap<>();
 private static void tick(TickEvent.ServerTickEvent e){
  if(e.phase!=TickEvent.Phase.END)return;
  marks.replaceAll((target,remaining)->0);
  for(ServerPlayer p:e.getServer().m_6846_().m_11314_()){
   if(!p.m_6084_())continue;
   long now=Seven.now(p);
   var s=Seven.states.get(p);
   var q = Powers.players.get(p);
   var levels = Hybrid.refresh(p, s, q, now);
   if(s!=null){
    sync(p, PRISM, levels.prism(), (int)(s.chain - now));
    int meals=s.meals.isEmpty()?0:s.food(now);
    // Display the next expiry; each dish keeps its own five/ten minute timer.
    if(meals>0&&Seven.has(p,"heart"))sync(p,FEAST,meals,(int)(Collections.min(s.meals.values())-now));
    else sync(p,FEAST,0,0);
   }
   var drum=Mandate.drums.get(p);
   if(drum!=null&&drum.live(p,now))
    marks.merge(drum.focus,(int)(drum.until-now),Math::max);
   if (q == null) continue;
   sync(p, PET, levels.yin(), (int)(q.spellUntil - now));
   sync(p, SPELL, levels.yang(), (int)(q.petUntil - now));
   sync(p,BANE,q.charges>0&&Seven.has(p,"bane")?q.charges:0,-1);
   int remaining=Powers.finishFlightTick(p,q,now);
   sync(p,HOVER,remaining>0?1:0,remaining);
  }
  // Multiple owners can mark the same target; the last surviving mark wins.
  marks.entrySet().removeIf(entry->{
   var t=entry.getKey();int left=entry.getValue();
   if(t.m_6084_())sync(t,DRUM,1,left);
   return left==0||!t.m_6084_();
  });
 }
}

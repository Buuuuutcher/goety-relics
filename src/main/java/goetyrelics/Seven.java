package goetyrelics;
import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;

import com.Polarice3.Goety.utils.SEHelper;

import net.minecraft.world.item.*;
import net.minecraft.world.effect.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.registries.ForgeRegistries;
import top.theillusivec4.curios.api.*;
import com.Polarice3.Goety.common.entities.ally.Summoned;
import com.Polarice3.Goety.common.events.spell.*;
import com.Polarice3.Goety.api.magic.SpellType;
class Seven extends GoetyRelics.Relic {
 final String k;
 Seven(String key,String... lines){super(lines);k=key;}
 @Override public void m_7373_(ItemStack stack,net.minecraft.world.level.Level level,List<Component> text,TooltipFlag flag){
  if(k.equals("mandate"))FusionStyle.armyTooltip(k,text);
  for(String line:lines)text.add(Tips.text(line));
 }
 static boolean has(LivingEntity p,String key){
  if(!Rules.enabled(key))return false;
  if(key.equals("prism")&&Fusion.active(p,"balance"))return true;
  var i=GoetyRelics.items.get(key);
  return i!=null&&CuriosApi.getCuriosInventory(p).map(h->h.isEquipped(i)).orElse(false);
 }
 @Override public boolean canEquip(SlotContext c,ItemStack s){return !has(c.entity(),k);}
 static void init(){
  var b=MinecraftForge.EVENT_BUS;
  b.addListener(EventPriority.LOW,Seven::hit);
  b.addListener(EventPriority.LOWEST,Seven::save);

  if(Content.delight()){
   b.addListener(EventPriority.LOWEST,Seven::meal);
   b.addListener(EventPriority.LOW,Seven::gain);
  }
 }
 static class State {
  long chain,primed,steam,recall;
  String school="";
  int steps,hold;
  boolean held;
  Map<String,Long> meals=new LinkedHashMap<>();
  int food(long now){meals.values().removeIf(t->t<=now);return meals.size();}
 }
 static final Map<ServerPlayer,State> states=new WeakHashMap<>();
 static State state(ServerPlayer p){return states.computeIfAbsent(p,x->new State());}
 static long now(ServerPlayer p){return p.m_9236_().m_46467_();}
 static void flash(LivingEntity t){
  if(Rules.visuals()&&t.m_9236_() instanceof ServerLevel l)l.m_8767_(ParticleTypes.f_123796_,t.m_20185_(),t.m_20186_()+1,t.m_20189_(),12,.45,.35,.45,.045);
 }
 static void say(ServerPlayer p,String key,Object... args){p.m_5661_(Component.m_237110_(key,args),true);}
 static List<Summoned> pets(ServerPlayer p,int rad){
  return p.m_9236_().m_6443_(Summoned.class,p.m_20191_().m_82400_(rad),q->q.m_6084_()&&q.getTrueOwner()==p&&q.m_20270_(p)<=rad);
 }
 static TagKey<DamageType> tag(String n){return TagKey.m_203882_(Registries.f_268580_,new ResourceLocation("goety",n));}
 static final TagKey<DamageType> FIRE=tag("fire_attacks"),ICE=tag("frost_attacks"),MAGIC=tag("no_knockback"),ELEMENT=tag("elemental");
 static void hit(LivingHurtEvent e){
  if(Pursuit.ghost(e.getSource()))return;
  if(e.getAmount()<=0||e.getEntity().m_9236_().m_5776_())return;
  var src=e.getSource();var t=e.getEntity();var a=src.m_7639_();
  Powers.hit(e);
  if(!(a instanceof ServerPlayer p)||!Rules.allows(p,t)||t==p||p.m_7307_(t))return;
  Powers.elements(e,p,now(p));
 }
 static void save(LivingDeathEvent e){
  if(!(e.getEntity() instanceof ServerPlayer p)||!has(p,"pact")||Set.of("fellOutOfWorld","genericKill").contains(e.getSource().m_19385_()))return;
  var d=p.getPersistentData();long time=now(p);
  if(d.m_128454_("MoonPactUntil")>time)return;
  for(var q:pets(p,12)){
   if(!Recruitment.eligible(q))continue;
   d.m_128356_("MoonPactUntil",time+Rules.cd(2400));q.m_146870_();e.setCanceled(true);
   p.m_21153_(Math.max(1,Rules.heal(p.m_21233_()*.30f)));Feedback.PACT.trigger(p,p);p.m_5661_(Component.m_237115_("message.goetyrelics.pact"),true);return;
  }
 }
 static void cast(ServerPlayer p,com.Polarice3.Goety.api.magic.ISpell spell){
  if(!has(p,"prism"))return;
  var type=spell.getSpellType();
  boolean general=type==null||type==SpellType.NONE;
  String school=general?"general/"+spell.getClass().getName():type.name();
  State s=state(p);long t=now(p);
  if(t>=s.chain)s.steps=0;
  boolean switchSchool=s.primed>t&&!school.equals(s.school);
  if(t>=s.primed||switchSchool){
   if(switchSchool){
    if(s.steps==2)Feedback.PRISM.trigger(p,p);
    s.steps=Math.min(3,s.steps+1);s.chain=t+160;
    say(p,"message.goetyrelics.resonance",s.steps,Tips.number(Rules.damage(s.steps*10))+"%");
   }else{
    say(p,"message.goetyrelics.prism",general?Component.m_237115_("message.goetyrelics.general"):type.getName());
   }
  }
  // Same-school casts renew the opportunity to switch, not the damage stacks.
  s.primed=t+160;s.school=school;
 }
 static void meal(LivingEntityUseItemEvent.Finish e){
  if(!(e.getEntity() instanceof ServerPlayer p)||!has(p,"heart"))return;
  var stack=e.getItem();var food=stack.getFoodProperties(p);
  if(food==null||food.m_38744_()<8)return;
  State s=state(p);long t=now(p);s.food(t);String id=ForgeRegistries.ITEMS.getKey(stack.m_41720_()).toString();
  s.meals.remove(id);s.meals.put(id,t+(id.startsWith("goetydelight:")?12000:6000));if(s.meals.size()>4)s.meals.remove(s.meals.keySet().iterator().next());
  say(p,"message.goetyrelics.abundance",s.meals.size());
 }
 static void gain(ChangeSoulEnergyEvent.Gain e){
  if(e.getEntity() instanceof ServerPlayer p&&has(p,"heart")&&e.getSoulChange()>0){
   int layers=state(p).food(now(p));
   if(layers>0)e.setSoulChange((int)Math.min(Integer.MAX_VALUE,Math.round(e.getSoulChange()*(1+.05*layers))));
  }
 }
 @Override public void onUnequip(SlotContext c,ItemStack to,ItemStack from){
  if (!(c.entity() instanceof ServerPlayer p)) return;
  if (k.equals("drum")) Mandate.stopDrum(p);
  if (k.equals("flute")) {
   var state = states.get(p);
   if (state != null) { state.hold = 0; state.held = false; }
  }
 }
 @Override public void curioTick(SlotContext c,ItemStack stack){
  if(!Rules.enabled(k))return;
  if(!(c.entity() instanceof ServerPlayer p))return;
  long time=now(p);
  if(k.equals("reins")&&time%20==0&&p.m_20202_() instanceof LivingEntity h&&h.m_6084_()){
   h.m_7292_(new MobEffectInstance(MobEffects.f_19596_,45,0,false,false,true));
   h.m_7292_(new MobEffectInstance(MobEffects.f_19606_,45,0,false,false,true));
   if(time%100==0 && h.m_21223_()<h.m_21233_() && SEHelper.getSESouls(p)>=1 && SEHelper.decreaseSESouls(p,1))h.m_5634_(Rules.heal(2F));
  }
  if(k.equals("heart")&&time%100==0){
   int layers=state(p).food(time);if(layers>0)p.m_5634_(Rules.heal(.5f*layers));
  }
  if(!k.equals("flute"))return;
  State s=state(p);
  if(!p.m_6144_()||!p.m_21205_().m_41619_()||p.m_146909_()>-45){s.hold=0;s.held=false;return;}
  if(s.held||++s.hold<20)return;s.held=true;
  if(time<s.recall){say(p,"message.goetyrelics.flute_cooldown",(s.recall-time+19)/20);return;}
  int count=0;
  for(var q:pets(p,32)){
   if(q.m_20159_()||q.m_20160_()||q.isStaying())continue;
   for(int j=0;j<12;j++){
    double angle=(count+j)*2.4,r=2+j*.27;
    double x=p.m_20185_()+Math.cos(angle)*r,z=p.m_20189_()+Math.sin(angle)*r;
    var feet=net.minecraft.core.BlockPos.m_274561_(x,p.m_20186_()+.1,z);
    var floor=p.m_9236_().m_8055_(feet.m_7495_());
    if(!floor.m_280296_()||!p.m_9236_().m_8055_(feet).m_60795_()||!p.m_9236_().m_8055_(feet.m_7494_()).m_60795_())continue;
    if(q.m_20984_(feet.m_123341_()+.5,feet.m_123342_(),feet.m_123343_()+.5,false)){
     Mandate.recall(p,q);q.m_6710_(null);q.m_21573_().m_26573_();count++;break;
    }
   }
  }
  if(count>0){s.recall=time+Rules.cd(400);flash(p);
   var note=ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("minecraft","block.note_block.flute"));
   if(Rules.audio()&&note!=null)p.m_9236_().m_5594_(null,p.m_20183_(),note,net.minecraft.sounds.SoundSource.PLAYERS,1f,.8f);}
  say(p,"message.goetyrelics.recall",count);
 }
}


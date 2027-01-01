package goetyrelics;
import java.util.*;
import com.Polarice3.Goety.common.entities.ally.Summoned;
import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.utils.ServantUtil;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.effect.*;
import net.minecraftforge.registries.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.damagesource.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import top.theillusivec4.curios.api.SlotContext;

public final class Mandate extends Seven {
 Mandate(){super("mandate",
  "tip.goetyrelics.mandate.0",
  "tip.goetyrelics.mandate.1",
  "tip.goetyrelics.mandate.2",
  "tip.goetyrelics.mandate.3",
  "tip.goetyrelics.mandate.4",
  "tip.goetyrelics.mandate.5",
  "tip.goetyrelics.mandate.6",
  "tip.goetyrelics.mandate.7");}
 private static final DeferredRegister<MobEffect> EFFECTS=DeferredRegister.create(ForgeRegistries.MOB_EFFECTS,"goetyrelics");
 static final RegistryObject<MobEffect> WILL=EFFECTS.register("legion_will",()->new Seal(true));
 static final RegistryObject<MobEffect> MARK=EFFECTS.register("royal_decree",()->new Seal(false));
 private static final class Seal extends MobEffect {
  private final boolean armyBuff;
  Seal(boolean will){
   super(will?MobEffectCategory.BENEFICIAL:MobEffectCategory.HARMFUL,will?0x41DCA0:0xDF384A);
   armyBuff=will;
   if(!will)return;
   Attribute[] stats={Attributes.f_22276_,Attributes.f_22281_,Attributes.f_22279_,Attributes.f_22278_};
   double[] values={.2,.15,.15,.3};
   for(int i=0;i<stats.length;i++){
    String key=UUID.nameUUIDFromBytes(("goetyrelics:mandate/"+i).getBytes(java.nio.charset.StandardCharsets.UTF_8)).toString();
    m_19472_(stats[i],key,values[i],i==3?AttributeModifier.Operation.ADDITION:AttributeModifier.Operation.MULTIPLY_TOTAL);
   }
  }
  @Override public double m_7048_(int level,AttributeModifier modifier){
   return Rules.enabled("mandate")?super.m_7048_(level,modifier)*(armyBuff?Rules.army():1):0;
  }
  // Refresh runs remove then add. Scale both ways, even when the effect
  // is still in the effect map (e.g. removeAllEffects).
  private void change(LivingEntity e,AttributeMap attrs,int level,boolean add){
   boolean sync=armyBuff && e instanceof Summoned && !e.m_9236_().m_5776_() && e.m_6084_();
   float hp=sync?e.m_21223_():0, before=sync?e.m_21233_():0;
   if(add)super.m_6385_(e,attrs,level);
   else super.m_6386_(e,attrs,level);
   if(sync && e.m_6084_()){
    float after=e.m_21233_();
    if(after!=before)e.m_21153_(ArmyHealth.scale(hp,before,after));
   }
  }
  @Override public void m_6385_(LivingEntity e,AttributeMap attrs,int level){change(e,attrs,level,true);}
  @Override public void m_6386_(LivingEntity e,AttributeMap attrs,int level){change(e,attrs,level,false);}
 }
 private static final ResourceKey<DamageType> SHARE=ResourceKey.m_135785_(Registries.f_268580_,new ResourceLocation("goetyrelics","guard"));
 static final Map<ServerPlayer,Army> armies=new IdentityHashMap<>();
 static void register(net.minecraftforge.eventbus.api.IEventBus modBus){
  EFFECTS.register(modBus);
  var bus=MinecraftForge.EVENT_BUS;
  bus.addListener(EventPriority.LOWEST,Mandate::target);
  bus.addListener(EventPriority.LOWEST,Mandate::damage);
  bus.addListener(EventPriority.LOW,Mandate::combat);
  bus.addListener(EventPriority.LOWEST,Mandate::victory);
  bus.addListener(Mandate::leave);
  bus.addListener((net.minecraftforge.event.TickEvent.ServerTickEvent e)->{
   if(e.phase!=net.minecraftforge.event.TickEvent.Phase.END)return;
   if(!drums.isEmpty())for(var p:List.copyOf(drums.keySet())){
    var d=drums.get(p);long t=now(p);
    if(!d.live(p,t))stopDrum(p);
    else if(t>=d.nextCheck)d.update(p,t);
   }
   if(armies.isEmpty())return;
   for(var p:List.copyOf(armies.keySet()))if(!active(p))clear(p);
  });
  bus.addListener((net.minecraftforge.event.entity.EntityJoinLevelEvent e)->{
   if(e.getLevel() instanceof ServerLevel && e.getEntity() instanceof Summoned q){
    if(!armies.isEmpty()&&q.getTrueOwner() instanceof ServerPlayer p){
     var a=armies.get(p);
     if(a!=null&&p.m_9236_()==e.getLevel()&&p.m_20280_(q)<=4096){
      a.known.add(q);a.nextCheck=0;
     }
    }
   }
  });
  bus.addListener((net.minecraftforge.event.server.ServerStoppedEvent e)->{armies.clear();drums.clear();});
 }
 static void boost(Summoned q,boolean on){
  if(on){
   var active=q.m_21124_(WILL.get());
   if(active==null||active.m_19557_()<=30)
    q.m_7292_(new MobEffectInstance(WILL.get(),130,0,false,false,true));
  }else q.m_21195_(WILL.get());
 }
 static boolean valid(ServerPlayer p,Summoned q){
  return q.m_6084_()&&!q.m_213877_()&&q.m_9236_()==p.m_9236_()&&p.m_20280_(q)<=4096&&q.getTrueOwner()==p;
 }
 static final Map<ServerPlayer,Order> drums=new IdentityHashMap<>();
 static void stopDrum(ServerPlayer p){
  var d=drums.remove(p);if(d!=null)d.stop();
 }
 static class Order {
  final int radius,duration;
  final List<Summoned> guards=new ArrayList<>();
  Order(int radius,int duration){this.radius=radius;this.duration=duration;}
  boolean live(ServerPlayer p,long t){
   return focus!=null&&t<until&&p.m_6084_()&&!p.m_5833_()&&eligible(p,focus)
    &&(this instanceof Army?active(p):has(p,"drum"));
  }
  void update(ServerPlayer p,long t){
   for(var q:List.copyOf(ordered))if(!canFocus(p,q))release(q);
   guards.clear();guards.addAll(pets(p,radius));
   nextCheck=t+10;
   direct(p,t);
  }
  LivingEntity focus;
  long until,nextCheck;
  final Set<Summoned> recalled=Collections.newSetFromMap(new WeakHashMap<>());
  final Set<Summoned> ordered=Collections.newSetFromMap(new IdentityHashMap<>());
  void release(Summoned q){
   if(!ordered.remove(q)||q.getPriorityTarget()!=focus)return;
   var other=q.m_5448_();
   q.setPriorityTime(0);
   q.setPriorityPos(null);
   q.setPriorityTarget(null);
   if(other!=null&&other!=focus&&other.m_6084_()&&q.m_6779_(other))q.m_6710_(other);
  }
  void stop(){
   for(var q:List.copyOf(ordered))release(q);
   recalled.clear();focus=null;until=0;
  }
  boolean canFocus(ServerPlayer p,Summoned q){
   return valid(p,q)&&p.m_20280_(q)<=radius*radius&&!q.isStaying()&&q.getPacifyTick()<=0&&q!=focus
    &&q.m_6779_(focus)&&!q.m_7307_(focus)&&!ServantUtil.nullifyTarget(q,focus);
  }
  void direct(ServerPlayer p,long t){
   if(focus==null)return;
   if(t>=until||!eligible(p,focus)){stop();return;}
   for(var q:guards){
    if(!canFocus(p,q)){release(q);continue;}
    if(recalled.contains(q))continue;
    if(ordered.contains(q)&&q.getPriorityTarget()!=null&&q.getPriorityTarget()!=focus)continue;
    if(ordered.add(q)||q.getPriorityTarget()!=focus||q.m_5448_()!=focus){
     if(q.m_5448_()!=focus)q.m_21573_().m_26573_();
     q.setPriorityTarget(focus);
    }
    q.setPriorityTime((int)(until-t));
    q.setPriorityPos(focus.m_20183_());
   }
  }
  void order(ServerPlayer p,LivingEntity v){
   long t=now(p);
   if(focus!=v)stop();
   recalled.clear();focus=v;until=t+duration;

   if(t>=nextCheck)update(p,t);
   else direct(p,t);
  }
 }
 static class Army extends Order {
  Army(){super(64,200);}
  final Set<Summoned> known=new LinkedHashSet<>();
  final Map<Mob,Assignment> assigned=new WeakHashMap<>();
  record Assignment(Summoned guard,long until){}
  Map<Summoned,Long> fed=new WeakHashMap<>();
  Map<Summoned,Integer> load=new IdentityHashMap<>();
  long nextHeal,nextScan,nextReset,retry,movementCheck;
  net.minecraft.world.phys.Vec3 scanCenter;
  // Keep only targets redirected by us, separate from the short-lived load-balancing cache.
  final Map<Mob,Summoned> diverted=new WeakHashMap<>();
  @Override void order(ServerPlayer p,LivingEntity v){
   long t=now(p);
   if(guards.isEmpty()&&t>=retry){retry=t+20;nextScan=nextCheck=0;}
   super.order(p,v);
  }
  int cursor;
  boolean sending;
  void update(ServerPlayer p,long t){
   if(t>=nextScan || (t>=movementCheck && scanCenter!=null && p.m_20182_().m_82554_(scanCenter)>=8)){
    known.addAll(pets(p,64));
    scanCenter=p.m_20182_();
    movementCheck=t+40;
    nextScan=t+200;
   }
   boolean first=guards.isEmpty();
   for(var q:guards)if(!valid(p,q)){
    release(q);
    if(q.getTrueOwner()==p)boost(q,false);
   }
   guards.clear();
   for(var it=known.iterator();it.hasNext();){
    var q=it.next();
    if(!q.m_6084_()||q.m_213877_()||q.m_9236_()!=p.m_9236_()||q.getTrueOwner()!=p){it.remove();continue;}
    double distanceSq=p.m_20280_(q);
    if(distanceSq<=4096){guards.add(q);boost(q,true);}
    else if(distanceSq>80*80)it.remove();
   }
   nextCheck=t+10;
   direct(p,t);
   diverted.entrySet().removeIf(e->e.getKey().m_5448_()!=e.getValue()||!e.getKey().m_6084_());
   // Catch pre-existing mob targets only on gaining the first guard.
   if(first&&!guards.isEmpty()){
    for(Mob m:p.m_9236_().m_6443_(Mob.class,p.m_20191_().m_82400_(64),x->x.m_5448_()==p)){
     var replacement=redirect(m,p);
     if(replacement instanceof Summoned guard){m.m_6710_(guard);if(m.m_5448_()==guard)diverted.put(m,guard);}
    }
   }
  }
 }
 static boolean active(ServerPlayer p){
  return armies.containsKey(p)&&p.m_6084_()&&!p.m_5833_()&&has(p,"mandate");
 }
 static boolean eligible(ServerPlayer p,LivingEntity v){
  return Rules.allows(p,v)&&v!=p&&v.m_6084_()&&!v.m_213877_()&&!v.m_5833_()&&p.m_9236_()==v.m_9236_()
   &&!p.m_7307_(v)&&!v.m_7307_(p)
   &&!(v instanceof IOwned owned&&owned.getMasterOwner()==p)
   &&!(v instanceof OwnableEntity pet&&pet.m_269323_()==p);
 }
 static void clear(ServerPlayer p){
  var a=armies.remove(p);if(a==null)return;
  a.stop();
  for(var q:a.guards)boost(q,false);
  for(var entry:a.diverted.entrySet()){
   var mob=entry.getKey();var guard=entry.getValue();
   if(mob.m_6084_()&&mob.m_5448_()==guard&&mob.m_21188_()!=guard){
    mob.m_6710_(null);
   }
  }
 }
 static void recall(ServerPlayer p,Summoned q){
  Order a=armies.get(p);if(a==null)a=drums.get(p);
  if(a!=null&&a.focus!=null){a.recalled.add(q);a.release(q);}
 }
 static void leave(EntityLeaveLevelEvent e){
  if(e.getEntity() instanceof ServerPlayer p){stopDrum(p);clear(p);}
  else if(e.getEntity() instanceof Summoned q&&!e.getLevel().m_5776_()){
   for(var d:drums.values()){d.release(q);d.guards.remove(q);}
   for(var a:armies.values()){a.release(q);a.known.remove(q);if(a.guards.remove(q)){a.load.remove(q);boost(q,false);}}
  }
 }
 @Override public void onUnequip(SlotContext ctx,ItemStack to,ItemStack from){if(ctx.entity() instanceof ServerPlayer p)clear(p);}
 @Override public void curioTick(SlotContext ctx,ItemStack s){
  if(!(ctx.entity() instanceof ServerPlayer p))return;
  if(!Rules.enabled("mandate")||!p.m_6084_()||p.m_5833_()){clear(p);return;}
  var a=armies.computeIfAbsent(p,k->new Army());long t=now(p);
  if(t>=a.nextCheck)a.update(p,t);
  else if(a.focus!=null&&(t>=a.until||!a.focus.m_6084_()))a.stop();
 }
 public static LivingEntity redirect(Mob m,LivingEntity target){
  if(!(target instanceof ServerPlayer p)||m.m_9236_()!=p.m_9236_())return target;
  Army a=armies.get(p);if(a==null||a.guards.isEmpty()||!active(p)||m.m_7307_(p))return p;
  if(!Rules.allows(p,m)||m instanceof Summoned own&&own.getTrueOwner()==p)return p;
  long t=now(p);if(t>=a.nextReset){a.load.clear();a.assigned.clear();a.nextReset=t+60;}
  var cached=a.assigned.get(m);
  if(cached!=null&&cached.until()>t&&valid(p,cached.guard())&&!m.m_7307_(cached.guard()))return cached.guard();
  LivingEntity best=p;double score=Double.MAX_VALUE;
  int n=a.guards.size();
  for(int i=0;i<n;i++){
   if(i>=8&&best!=p)break;
   if(a.cursor>=n)a.cursor=0;
   var q=a.guards.get(a.cursor++);
   if(q==m||!valid(p,q)||m.m_7307_(q))continue;
   double cost=Math.sqrt(m.m_20280_(q)) + 8*a.load.getOrDefault(q,0) - Math.min(12,q.m_21223_()*.2);
   if(cost<score){best=q;score=cost;}
  }
  if(best instanceof Summoned q){a.load.merge(q,1,Integer::sum);a.assigned.put(m,new Army.Assignment(q,t+20));}
  return best;
 }
 public static int head(Mob m,int id){
  if(id<=0||!(m.m_9236_() instanceof ServerLevel level)||armies.isEmpty())return id;
  return level.m_6815_(id) instanceof ServerPlayer p?redirect(m,p).m_19879_():id;
 }
 static void target(LivingChangeTargetEvent e){
  if((armies.isEmpty()&&drums.isEmpty())||!(e.getEntity() instanceof Mob m)||m.m_9236_().m_5776_())return;
  if(m instanceof Summoned q&&q.getTrueOwner() instanceof ServerPlayer owner){
   Order a=armies.get(owner);if(a==null)a=drums.get(owner);
   if(a!=null&&a.focus!=null&&a.ordered.contains(q)&&q.getPriorityTarget()==a.focus
     &&e.getNewTarget()!=a.focus&&a.live(owner,now(owner))&&a.canFocus(owner,q)){
    e.setNewTarget(a.focus);return;
   }
  }
  if(e.getNewTarget() instanceof ServerPlayer p && redirect(m,p) instanceof Summoned guard){
   e.setNewTarget(guard);
   armies.get(p).diverted.put(m,guard);
  }
 }
 static void damage(LivingDamageEvent e){
  if(!(e.getEntity() instanceof ServerPlayer p)||e.getAmount()<=0)return;
  var a=armies.get(p);if(a==null||!active(p)||a.sending||a.guards.isEmpty()||Set.of("genericKill","fellOutOfWorld").contains(e.getSource().m_19385_()))return;
  var alive=new ArrayList<Summoned>();for(var q:a.guards)if(valid(p,q))alive.add(q);
  if(alive.isEmpty())return;
  var src=new DamageSource(p.m_9236_().m_9598_().m_175515_(Registries.f_268580_).m_246971_(SHARE));
  float each=e.getAmount()*.4f/alive.size();int taken=0;
  a.sending=true;
  try{for(var q:alive)if(q.m_6469_(src,each))taken++;}finally{a.sending=false;}
  e.setAmount(e.getAmount()-taken*each);
 }
 static void combat(LivingHurtEvent e){
  if(Pursuit.ghost(e.getSource()))return;
  if(e.getAmount()<=0)return;
  var src=e.getSource().m_7639_();var v=e.getEntity();
  if(src instanceof Summoned pet&&pet.getTrueOwner() instanceof ServerPlayer caster&&!Rules.allows(caster,v))return;
  if(Rules.enabled("mandate")&&src instanceof Summoned && v.m_21023_(MARK.get()))e.setAmount(e.getAmount()*(1+Rules.damage(.10f)));
  if(src instanceof Summoned q&&!drums.isEmpty()&&q.getTrueOwner() instanceof ServerPlayer owner){
   var d=drums.get(owner);
   if(d!=null&&d.focus==v&&d.live(owner,now(owner)))e.setAmount(e.getAmount()*(1+Rules.damage(.15f)));
  }
  if(!(src instanceof ServerPlayer p)||!eligible(p,v)||!p.m_6084_()||p.m_5833_())return;
  if(has(p,"drum"))drums.computeIfAbsent(p,k->new Order(24,100)).order(p,v);
  if(!has(p,"mandate"))return;
  var army = armies.computeIfAbsent(p,k->new Army());
  v.m_7292_(new MobEffectInstance(MARK.get(),200,0,false,false,true));
  Feedback.MARK.trigger(p,v);
  army.order(p,v);
 }
 static void victory(LivingDeathEvent e){
  if(e.getEntity().m_9236_().m_5776_()||!(e.getEntity() instanceof Enemy)||!(e.getSource().m_7639_() instanceof Summoned q)||q==e.getEntity()||!(q.getTrueOwner() instanceof ServerPlayer p))return;
  if (!active(p)) {
   if (has(p, "legion")) q.m_5634_(Rules.heal(2F));
   return;
  }
  if (!q.m_6084_() || q.m_7307_(e.getEntity())) return;
  var a = armies.get(p);
  long t=now(p);
  if(t>=a.fed.getOrDefault(q,0L)){q.m_5634_(Rules.heal(3));a.fed.put(q,t+Rules.cd(20));}
  if(t>=a.nextHeal){p.m_5634_(Rules.heal(1));a.nextHeal=t+Rules.cd(20);}
 }
}


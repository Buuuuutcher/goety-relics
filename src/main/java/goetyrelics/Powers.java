package goetyrelics;
import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.effect.*;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.InteractionResult;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import com.Polarice3.Goety.common.entities.ally.*;
import com.Polarice3.Goety.common.entities.projectiles.Fangs;
import com.Polarice3.Goety.common.entities.projectiles.SpellEntity;
import com.Polarice3.Goety.common.events.spell.*;
import com.Polarice3.Goety.common.items.curios.TargetingMonocleItem;
import com.Polarice3.Goety.api.items.magic.*;
import com.Polarice3.Goety.api.magic.SpellType;
import com.Polarice3.Goety.utils.*;
import static goetyrelics.Seven.*;
import static goetyrelics.Fusion.worn;

public final class Powers {
 static void init(){
  var bus=MinecraftForge.EVENT_BUS;
  bus.addListener(EventPriority.HIGHEST,Powers::drops);
  bus.addListener(EventPriority.LOWEST,Powers::healed);
  bus.addListener(EventPriority.LOWEST,Powers::death);
  bus.addListener(EventPriority.HIGH,Powers::swap);
  bus.addListener(EventPriority.LOWEST,Powers::food);
  bus.addListener(EventPriority.LOWEST,Powers::spawn);
  bus.addListener(EventPriority.LOWEST,Recruitment::converted);
  bus.addListener(EventPriority.LOWEST,Powers::beginUse);
  bus.addListener(EventPriority.LOWEST,Powers::casting);
  bus.addListener(Powers::living);
  bus.addListener(EventPriority.LOWEST,Powers::playerMotion);
  bus.addListener(Powers::smoke);
  bus.addListener((net.minecraftforge.event.server.ServerStoppedEvent event) -> {
   clouds.clear();
   players.clear();
   curses.clear();
   frozen.clear();
   Seven.states.clear();
  });
 }
 static class Status {
  long focusResultTick=Long.MIN_VALUE;
  long hoverAt=-100,channelAt=-100,instantUntil=-100;
  boolean suspended,castPending;
  long swap,cleanse,spellUntil,petUntil,pulse,spellNext,petNext,lockUntil;
  int spells,pets,charges,hover,lock=-1;
  boolean feeding;
  Curse casting,channel;
  long castTick=-1;
  UUID donor;
 }
 static final Map<ServerPlayer,Status> players=new WeakHashMap<>();
 static Status of(ServerPlayer p){return players.computeIfAbsent(p,k->new Status());}
 static ServerPlayer owner(Entity a){
  if(a instanceof ServerPlayer p)return p;
  return a instanceof Summoned q&&q.getTrueOwner() instanceof ServerPlayer p?p:null;
 }
 static void drops(LivingDropsEvent e){
  var p=owner(e.getSource().m_7639_());
  if(p==null||!Rules.allows(p,e.getEntity())||!(e.getEntity() instanceof Mob m)||m.m_6095_().m_204039_(com.Polarice3.Goety.init.ModTags.EntityTypes.UNWRECKABLE)||owner(m)==p)return;
  var ring=worn(p,"avarice");
  if(ring.m_41619_() || (ring.m_41783_()!=null && ring.m_41783_().m_128471_("KeepGear")))return;
  int sum=0;
  for(var it=e.getDrops().iterator();it.hasNext();){
   ItemStack s=it.next().m_32055_();
   if(s.m_41763_()){
    sum+=s.m_41613_()*(10<<Math.min(5,s.m_41791_().ordinal()));
    it.remove();
   }
  }
  if(sum>0)SEHelper.increaseSouls(p,sum);
 }
 static void food(LivingEntityUseItemEvent.Finish e){
  if(e.getEntity() instanceof ServerPlayer p&&e.getItem().m_150930_(Items.f_42583_)&&has(p,"supper"))p.m_21195_(MobEffects.f_19612_);
 }
 private static boolean isLegacyNecro(Summoned q){
  return net.minecraftforge.fml.ModList.get().isLoaded("goeticlegacy") && Legacy.necromancy(q);
 }
 static void feed(ServerPlayer p,ItemStack s){
  var tag=s.m_41784_();int n=tag.m_128451_("Flesh"),old=n;
  var inv=p.m_150109_();
  for(int i=0;i<36&&n<1024;i++){
   var f=inv.m_8020_(i);
   if(f.m_150930_(Items.f_42583_)){
    int count=Math.min(1024-n,f.m_41613_());n+=count;f.m_41774_(count);inv.m_6596_();
   }
  }
  if(n>0){
   if(LichdomHelper.isLich(p)){
    if(now(p)%100==0){
     int prev=SEHelper.getSoulAmountInt(p);
     SEHelper.increaseSouls(p,5);
     if(SEHelper.getSoulAmountInt(p)>prev)n--;
    }
   }else if(p.m_36324_().m_38702_()<=16){
    p.m_36324_().m_38707_(4,.25f);n--;
   }
   if(n>0&&now(p)%100==0)for(var q:pets(p,16)){
    if((ServantUtil.isNecroHeal(q)||isLegacyNecro(q))&&q.m_21223_()<q.m_21233_()*.5f){
     q.m_5634_(Rules.heal(4));if(--n==0)break;
    }
   }
  }
  if(old!=n)tag.m_128405_("Flesh",n);
 }
 static void healed(LivingHealEvent e){
  if(!(e.getEntity() instanceof Summoned q)||!q.m_21222_()||!(q.getTrueOwner() instanceof ServerPlayer p))return;
  float excess=e.getAmount()-Math.max(0,q.m_21233_()-q.m_21223_());
  if (excess <= 0) return;
  var status = players.get(p);
  if (status != null && status.feeding) return;
  var book=worn(p,"requiem");if(book.m_41619_())return;
  var tag=book.m_41784_();of(p).donor=q.m_20148_();
  tag.m_128350_("Reserve",Math.min(40,tag.m_128457_("Reserve")+excess));
 }
 static void share(ServerPlayer p,ItemStack s){
  if(now(p)%20!=0||s.m_41783_()==null)return;
  float pool=s.m_41783_().m_128457_("Reserve");if(pool<=0)return;
  var st=of(p);st.feeding=true;
  try{
   for(var q:pets(p,32)){
    if(!q.m_21222_()||q.m_20148_().equals(st.donor))continue;
    float hp=q.m_21223_(),use=Math.min(pool,q.m_21233_()-hp);
    if(use>0){q.m_5634_(Rules.heal(use));if(q.m_21223_()>hp)pool-=use;}
    if(pool<=0)break;
   }
   s.m_41784_().m_128350_("Reserve",pool);
  }finally{st.feeding=false;}
 }
 static void cleanse(ServerPlayer p){
  var s=of(p);if(now(p)<s.cleanse||s.charges>=8)return;
  s.cleanse=now(p)+20;s.charges++;if(s.charges==8)Feedback.BANE.trigger(p,p);say(p,"message.goetyrelics.bane",s.charges);
 }
 static void beginUse(LivingEntityUseItemEvent.Start e){
  if(e.getEntity() instanceof ServerPlayer p){
   var s=players.get(p);if(s!=null)s.channel=null;
  }
 }
 static void casting(CastingMagicEvent e){
  // Goety calls this after validating the focus on each charging/channel tick.
  if(e.getEntity() instanceof ServerPlayer caster&&e.getSpell()!=null&&has(caster,"wings")){
   var flight=of(caster);
   flight.channelAt=now(caster);
   flight.instantUntil=-100;
  }
 }
 record Curse(UUID owner,Class<?> spell,int charges){}
 public static int banePower(LivingEntity entity,com.Polarice3.Goety.api.magic.ISpell spell){
  if(!(entity instanceof ServerPlayer p)||spell==null)return 0;
  var s=players.get(p);
  return s!=null&&s.castTick==now(p)&&s.casting!=null&&s.casting.spell()==spell.getClass()?s.casting.charges()/2:0;
 }
 public static void endResult(LivingEntity entity){
  if(entity instanceof ServerPlayer p){
   var s=players.get(p);if(s!=null){s.casting=null;s.focusResultTick=Long.MIN_VALUE;}
  }
 }
 public static void resolved(LivingEntity caster,com.Polarice3.Goety.api.magic.ISpell spell){
  if(!(caster instanceof ServerPlayer p)||spell==null)return;
  of(p).focusResultTick=now(p);
  Seven.cast(p,spell);
  Hybrid.refresh(p, Seven.states.get(p), players.get(p), now(p));
  if(has(p,"wings")&&!p.m_20096_()&&!MobUtil.healthIsHalved(p)){
   var flight=of(p);
   // Instant, touch and block casts can finish without a single use-item tick.
   if(now(p)-flight.channelAt>1&&!usingWand(p)){
    flight.instantUntil=now(p)+20;
    flight.castPending=true;
   }
  }
  var s=players.get(p);
  if(s==null)return;
  s.casting=null;
  if((spell.getSpellType()!=SpellType.ILL&&!spell.getSpellTypes().contains(SpellType.ILL))||!has(p,"bane"))return;
  boolean channel=usingWand(p);
  if(!channel||s.channel==null||s.channel.spell()!=spell.getClass()){
   s.channel=new Curse(p.m_20148_(),spell.getClass(),s.charges);
   s.charges=0;
  }
  if(s.channel.charges()>0){s.casting=s.channel;s.castTick=now(p);}
  if(!channel)s.channel=null;
 }
 static void slowFall(ServerPlayer p){
  p.m_7292_(new MobEffectInstance(MobEffects.f_19591_,40,0,false,false,true));
 }
 static void stopVertical(LivingEntity p){
  p.f_19789_=0;
  var v=p.m_20184_();
  if(v.f_82480_!=0)p.m_20256_(new Vec3(v.f_82479_,0,v.f_82481_));
 }
 // Server players and client players are different objects, even in singleplayer.
 // Only the server decides whether the player has paid for a hover.
 private static final Map<LivingEntity,Double> altitude=new WeakHashMap<>();
 static void playerMotion(net.minecraftforge.event.TickEvent.PlayerTickEvent e){
  var p=e.player;
  if(!p.m_9236_().m_5776_())return;
  if(!RelicEffects.hovering(p)||p.m_6144_()||p.m_20096_()||p.m_20159_()||MobUtil.healthIsHalved(p)){
   altitude.remove(p);return;
  }
  stopVertical(p);
  if(e.phase==net.minecraftforge.event.TickEvent.Phase.START){
   altitude.put(p,p.m_20186_());
  }else{
   var y=altitude.remove(p);
   if(y==null)return;
   double dy=y-p.m_20186_();
   // Do not undo teleports or force the player through blocks.
   if(dy!=0&&Math.abs(dy)<.6&&p.m_9236_().m_45756_(p,p.m_20191_().m_82386_(0,dy,0)))
    p.m_6034_(p.m_20185_(),y,p.m_20189_());
  }
 }
 static boolean usingWand(ServerPlayer p){
  return p.m_6117_()&&p.m_21211_().m_41720_() instanceof IWand;
 }
 public static boolean holdingAltitude(ServerPlayer p){
  var s=players.get(p);
  return s!=null&&s.suspended&&now(p)-s.hoverAt<=1;
 }
 // Run once after the world tick, independent of Curios and use-item tick order.
 static int finishFlightTick(ServerPlayer p,Status s,long time){
  boolean grounded=p.m_20096_();
  if(grounded)s.hover=0;
  boolean charging=time-s.channelAt<=1||usingWand(p);
  boolean requested=charging||time<s.instantUntil;
  boolean eligible=requested&&!grounded&&!p.m_6144_()&&!p.m_20159_()&&!p.m_5833_()
    &&s.hover<160&&!MobUtil.healthIsHalved(p)&&has(p,"wings");
  if(eligible&&s.hover%20==0&&!p.m_7500_()){
   eligible=SEHelper.getSoulsAmount(p,2);
   if(eligible)SEHelper.decreaseSoulsNoDiscount(p,2);
  }
  int remaining=0;
  if(eligible){
   remaining=160-s.hover;
   if(!charging)remaining=Math.min(remaining,(int)(s.instantUntil-time));
   if(!s.suspended)p.f_19864_=true;
   stopVertical(p);
   s.hoverAt=time;s.hover++;
  }else{
   if((s.suspended||s.castPending)&&!grounded&&!p.m_5833_())slowFall(p);
   s.instantUntil=-100;
  }
  s.castPending=false;
  s.suspended=eligible;
  return remaining;
 }
 static final Map<Entity,Curse> curses=new WeakHashMap<>();
 static void spawn(EntityJoinLevelEvent e){
  if(e.getLevel().m_5776_())return;
  var q=e.getEntity();
  // WandResults brackets the actual spell result, not the charging period.
  // MOB_SUMMONED alone is ambiguous: altar rituals and brews use it too.
  if(q instanceof Summoned pet && !e.loadedFromDisk() && pet.f_19797_==0 && pet.getTrueOwner() instanceof ServerPlayer master){
   Recruitment.finish(pet,false);
   var st=players.get(master);
   if(st!=null && st.focusResultTick==now(master))Recruitment.focus(pet);
  }
  Entity caster=q instanceof Fangs f?f.getOwner():q instanceof SpellEntity spell?spell.m_269323_():q instanceof Projectile proj?proj.m_19749_():null;
  if(!(caster instanceof ServerPlayer p))return;
  var s=players.get(p);
  if(s!=null&&s.casting!=null&&s.castTick==now(p))curses.put(q,s.casting);
 }
 private static final TagKey<net.minecraft.world.damagesource.DamageType> FORGE_MAGIC=
  TagKey.m_203882_(Registries.f_268580_,new ResourceLocation("forge","is_magic"));
 private static final net.minecraft.resources.ResourceKey<net.minecraft.world.damagesource.DamageType>
  DIRECT_MAGIC=net.minecraft.resources.ResourceKey.m_135785_(Registries.f_268580_,new ResourceLocation("minecraft","magic")),
  INDIRECT_MAGIC=net.minecraft.resources.ResourceKey.m_135785_(Registries.f_268580_,new ResourceLocation("minecraft","indirect_magic"));

 static void hit(LivingHurtEvent e){
  var src=e.getSource();var t=e.getEntity();var a=src.m_7639_();
  var p=owner(a);
  boolean servant=a instanceof Summoned;
  var curse=curses.get(src.m_7640_());
  boolean spell=curse!=null||src.m_7640_() instanceof com.Polarice3.Goety.api.entities.ISpellEntity||
   src.m_269533_(FORGE_MAGIC)||src.m_276093_(DIRECT_MAGIC)||src.m_276093_(INDIRECT_MAGIC)||
   src.m_269533_(MAGIC)||src.m_269533_(ELEMENT);
  // Keep servant spells on the servant side, even when the projectile carries its owner's school.
  if(GoetyRelics.items.containsKey("balance")&&!servant&&(a!=null||src.m_7640_()!=null||spell)){
   if(!(a instanceof ServerPlayer)){
    var master=Legacy.servantMaster(src);
    if(master!=null){p=master;servant=true;}
   }
   if(!servant&&(!spell||p==null)){
    var caster=Legacy.spellCaster(e);
    if(caster!=null){p=caster;spell=true;}
   }
  }
  if(p==null&&spell&&src.m_7640_() instanceof Projectile projectile){
   var shooter=projectile.m_19749_();p=owner(shooter);servant=shooter instanceof Summoned;
  }
  if(p==null||!Rules.allows(p,t)||p==t||p.m_7307_(t)||owner(t)==p||(!servant&&!spell))return;
  long time=now(p);
  var s=players.get(p);
  if(curse==null&&s!=null&&s.castTick==time&&!(src.m_7640_() instanceof Projectile)
    &&!(src.m_7640_() instanceof com.Polarice3.Goety.api.entities.ISpellEntity))curse=s.casting;
  if(!servant&&curse!=null&&curse.owner().equals(p.m_20148_())){
   e.setAmount(e.getAmount()*Hybrid.multiplier(curse.charges()));
   if(curse.charges()>=4)t.m_7292_(new MobEffectInstance(MobEffects.f_19613_,100,1));
  }
  if(!servant){
   int prism = Hybrid.prismLevel(p, Seven.states.get(p), time);
   if (prism > 0) e.setAmount(e.getAmount() * Hybrid.multiplier(prism));
  }
  if(!has(p,"balance"))return;
  s=of(p);
  if(s.spellUntil<=time)s.spells=0;
  if(s.petUntil<=time)s.pets=0;
  if(!servant){
   e.setAmount(e.getAmount()*Hybrid.multiplier(s.pets));
   if(time>=s.spellNext){s.spells=Math.min(5,s.spells+1);s.spellUntil=time+160;s.spellNext=time+20;}
  }else{
   e.setAmount(e.getAmount()*Hybrid.multiplier(s.spells));
   if(time>=s.petNext){s.pets=Math.min(5,s.pets+1);s.petUntil=time+160;s.petNext=time+20;}
  }
  if(s.pets==5&&s.spells==5&&s.pulse<=time){
   s.pulse=time+Rules.cd(400);
   p.m_5634_(Rules.heal(p.m_21233_()*.1f));flash(p);
   for(var q:pets(p,32))q.m_5634_(Rules.heal(q.m_21233_()*.1f));
  }
 }
 static class Ice {UUID owner;long end,next;boolean extended,boss;}
 static final Map<LivingEntity,Ice> frozen=new WeakHashMap<>();
 static final TagKey<EntityType<?>> BOSSES=TagKey.m_203882_(Registries.f_256939_,new ResourceLocation("forge","bosses"));
 public static void seal(LivingEntity t,Entity source,boolean boss){
  var p=owner(source);
  if(p==null||!Rules.allows(p,t)||p==t||owner(t)==p||p.m_7307_(t)||!has(p,"prison"))return;
  long time=now(p);var ice=frozen.get(t);
  if(ice!=null&&(time<ice.next||time<ice.end)){ice.boss|=boss;return;}
  ice=new Ice();ice.owner=p.m_20148_();ice.end=time+100;ice.next=time+Rules.cd(200);ice.boss=boss;frozen.put(t,ice);RelicEffects.ice(t,100);FrostFX.seal(t);
 }
 static void living(LivingEvent.LivingTickEvent e){
  var t=e.getEntity();if(t.m_9236_().m_5776_()||frozen.isEmpty())return;
  var ice=frozen.get(t);if(ice==null)return;
  long time=t.m_9236_().m_46467_();
  if(time>=ice.next&&time>=ice.end){frozen.remove(t);return;}
  if(time<ice.end&&time%10==0)FrostFX.rime(t);
  if(time<ice.end&&!ice.boss&&t instanceof Mob m&&!m.m_6095_().m_204039_(BOSSES)&&!(m instanceof net.minecraft.world.entity.boss.wither.WitherBoss)&&!(m instanceof net.minecraft.world.entity.boss.enderdragon.EnderDragon)){
   m.m_21573_().m_26573_();m.m_20256_(new Vec3(0,Math.min(0,m.m_20184_().f_82480_),0));
   m.m_7292_(new MobEffectInstance(MobEffects.f_19597_,3,9,false,false,false));
  }
 }
 static void splash(ServerPlayer p,LivingEntity t,int range,float amount){
  if(amount<=0)return;
  for(var x:t.m_9236_().m_6443_(LivingEntity.class,t.m_20191_().m_82400_(range),u->u!=t&&Rules.allows(p,u)&&u instanceof Enemy&&!(u instanceof Summoned)&&!p.m_7307_(u)&&u.m_20270_(t)<=range))
   x.m_6469_(p.m_269291_().m_269264_(),amount);
 }
 static void elements(LivingHurtEvent e,ServerPlayer p,long time){
  var src=e.getSource();var t=e.getEntity();boolean fire=src.m_269533_(FIRE),cold=src.m_269533_(ICE);
  boolean prison=has(p,"prison");
  if(!prison&&!has(p,"ember"))return;
  float base=e.getAmount();
  if(fire)t.m_20254_(5);
  if(prison){
   var ice=frozen.get(t);
   if(ice!=null&&time<ice.end&&p.m_20148_().equals(ice.owner)){
    if(fire){ice.end=time;RelicEffects.ice(t,0);e.setAmount(base*(1+Rules.damage(.5f)));FrostFX.melt(t);splash(p,t,5,Rules.damage(base*.6f));return;}
    if(cold){e.setAmount(base*(1+Rules.damage(.25f)));if(!ice.extended){ice.end+=40;ice.extended=true;FrostFX.seal(t);RelicEffects.ice(t,(int)(ice.end-time));}}
    else if(src.m_7640_()==p&&"player".equals(src.m_19385_())){ice.end=time;RelicEffects.ice(t,0);e.setAmount(base*(1+Rules.damage(.35f)));FrostFX.shatter(t);}
   }else if(t.m_146890_()&&(ice==null||time>=ice.next)){
    seal(t,p,false);
   }
  }
  if(cold&&t.m_6060_()){
   var s = state(p);
   if (time < s.steam) return;
   s.steam=time+Rules.cd(40);t.m_20095_();FrostFX.steam(t);e.setAmount(e.getAmount()+Rules.damage(base*.25f));splash(p,t,3,Rules.damage(base*.25f));
  }
 }
 static void lock(ServerPlayer p,int id){
  if(!has(p,"mirror"))return;
  var s=of(p);s.lock=id;s.lockUntil=now(p)+20;
 }
 static void tick(String key,ServerPlayer p,ItemStack item){
  if(key.equals("supper")&&now(p)%20==0)feed(p,item);
  if(key.equals("mirror")&&now(p)%10==0){
   p.m_21195_(MobEffects.f_19610_);
   var s=of(p);
   if(s.lockUntil>now(p)&&TargetingMonocleItem.isActive(item)&&p.m_9236_().m_6815_(s.lock) instanceof LivingEntity t&&Rules.allows(p,t)&&t!=p&&owner(t)!=p&&p.m_20270_(t)<=32&&p.m_142582_(t)&&!p.m_7307_(t))
    for(var q:p.m_9236_().m_6443_(Doppelganger.class,p.m_20191_().m_82400_(32),
      x->x.m_6084_()&&x.getTrueOwner()==p&&x.m_20270_(p)<=32&&x.m_6779_(t)))q.m_6710_(t);
  }
  if(key.equals("wings")&&usingWand(p))of(p);
 }
 static void swap(PlayerInteractEvent.RightClickItem e){
  var player=e.getEntity();
  if(!player.m_6144_()||!(e.getItemStack().m_41720_() instanceof IWand)||!has(player,"mirror"))return;
  var from=player.m_146892_();var to=from.m_82549_(player.m_20154_().m_82490_(32));
  Doppelganger best=null;float distance=33;
  for(var q:player.m_9236_().m_6443_(Doppelganger.class,player.m_20191_().m_82400_(32),x->x.getTrueOwner()==player&&x.m_6084_())){
   if(q.m_20270_(player)<distance&&q.m_20191_().m_82400_(.25).m_82371_(from,to).isPresent()&&player.m_142582_(q)){best=q;distance=q.m_20270_(player);}
  }
  if(best==null)return;
  e.setCancellationResult(InteractionResult.SUCCESS);e.setCanceled(true);
  if(!(player instanceof ServerPlayer p))return;
  var s=of(p);if(now(p)<s.swap){say(p,"message.goetyrelics.swap_cooldown");return;}
  var a=p.m_20182_();var b=best.m_20182_();
  if(!p.m_9236_().m_45756_(p,p.m_20191_().m_82383_(b.m_82546_(a)))||!p.m_9236_().m_45756_(best,best.m_20191_().m_82383_(a.m_82546_(b))))return;
  best.m_6021_(a.f_82479_,a.f_82480_,a.f_82481_);p.m_6021_(b.f_82479_,b.f_82480_,b.f_82481_);
  p.m_7292_(new MobEffectInstance(MobEffects.f_19609_,40));s.swap=now(p)+Rules.cd(120);flash(p);flash(best);
 }
 static void death(LivingDeathEvent e){
  if(!(e.getEntity() instanceof Doppelganger q)||!(q.getTrueOwner() instanceof ServerPlayer p)||!has(p,"mirror"))return;
  clouds.add(new Smoke((ServerLevel)q.m_9236_(),q.m_20182_(),p.m_20148_(),now(p)+60));
 }
 record Smoke(ServerLevel level,Vec3 pos,UUID owner,long end){}
 static final List<Smoke> clouds=new ArrayList<>();
 static void smoke(net.minecraftforge.event.TickEvent.ServerTickEvent e){
  if(e.phase!=net.minecraftforge.event.TickEvent.Phase.END||clouds.isEmpty())return;
  clouds.removeIf(c->{
   var l=c.level();long time=l.m_46467_();var a=c.pos();
   if(time>=c.end()||l.m_7654_()!=e.getServer())return true;
   if(time%5==0){
    if(Rules.visuals())l.m_8767_(net.minecraft.core.particles.ParticleTypes.f_123755_,a.f_82479_,a.f_82480_+.8,a.f_82481_,20,1.2,.6,1.2,.02);
    for(var t:l.m_6443_(LivingEntity.class,new net.minecraft.world.phys.AABB(a,a).m_82400_(3),x->x instanceof Enemy&&Rules.allows(c.owner(),x)&&!(x instanceof Summoned)&&!x.m_20148_().equals(c.owner())&&x.m_20182_().m_82554_(a)<=3))
     t.m_7292_(new MobEffectInstance(MobEffects.f_19610_,25));
   }
   return false;
  });
 }
}

package goetyrelics;

import com.Polarice3.Goety.api.entities.IOwned;
import java.util.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.ForgeRegistries;

/** COMMON file, server snapshot sent at login. No optional add-on classes here. */
public final class Rules {
 private static final ForgeConfigSpec SPEC;
 private static final Map<String,ForgeConfigSpec.BooleanValue> switches = new LinkedHashMap<>();
 private static final ForgeConfigSpec.BooleanValue pvp, otherPets, sounds, particles;
 private static final ForgeConfigSpec.DoubleValue damage, healing, cooldown, servants;

 static {
  var b = new ForgeConfigSpec.Builder();
  b.comment("服务器权威配置。修改后请重启服务器或单人游戏客户端，确保已有装备和属性同步。","关闭的饰品保留物品、配方与存储内容，依赖它的上位遗饰一并停用。").push("relics");
  switches.put("veil",b.comment("启用影袭手套的效果。").define("veil",true));
  switches.put("bell",b.comment("启用镰锤疾握的效果。").define("bell",true));
  switches.put("eclipse",b.comment("启用蚀月万象手的效果。").define("eclipse",true));
  switches.put("fault",b.comment("启用断层坠的效果。").define("fault",true));
  switches.put("caldera",b.comment("启用裂谷獠冠的效果。").define("caldera",true));
  switches.put("muster",b.comment("启用点兵印戒的效果。").define("muster",true));
  switches.put("legion",b.comment("启用不归军旗的效果。").define("legion",true));
  switches.put("barrage",b.comment("启用爆矢护符的效果。").define("barrage",true));
  switches.put("watch",b.comment("启用猫瞳更铃的效果。").define("watch",true));
  switches.put("skip",b.comment("启用逐浪绸履的效果。").define("skip",true));
  switches.put("drum",b.comment("启用军团战鼓的效果。").define("drum",true));
  switches.put("pact",b.comment("启用替死图腾的效果。").define("pact",true));
  switches.put("flute",b.comment("启用招魂骨笛的效果。").define("flute",true));
  switches.put("prism",b.comment("启用万法棱镜的效果。").define("prism",true));
  switches.put("ember",b.comment("启用霜焰余烬的效果。").define("ember",true));
  switches.put("heart",b.comment("启用饕餮之心的效果。").define("heart",true));
  switches.put("reins",b.comment("启用驭灵之缰的效果。").define("reins",true));
  switches.put("mandate",b.comment("启用冥府敕令 · 万军之主的效果。").define("mandate",true));
  switches.put("avarice",b.comment("启用贪欲魔戒的效果。").define("avarice",true));
  switches.put("mirror",b.comment("启用幻身单片镜的效果。").define("mirror",true));
  switches.put("codex",b.comment("启用万象法典的效果。").define("codex",true));
  switches.put("supper",b.comment("启用腐食吊坠的效果。").define("supper",true));
  switches.put("requiem",b.comment("启用死亡圣典的效果。").define("requiem",true));
  switches.put("balance",b.comment("启用两仪天衡的效果。").define("balance",true));
  switches.put("bane",b.comment("启用万厄归一的效果。").define("bane",true));
  switches.put("prison",b.comment("启用极寒永狱的效果。").define("prison",true));
  switches.put("wings",b.comment("启用御风金翎的效果。").define("wings",true));
  switches.put("ghost_ring",b.comment("启用幽魂指环的效果。").define("ghost_ring",true));
  switches.put("claw",b.comment("启用摄魂魔爪的效果。").define("claw",true));
  switches.put("grasp",b.comment("启用冥府之握的效果。").define("grasp",true));
  switches.put("astral_crown",b.comment("启用万法星冕的效果。").define("astral_crown",true));
  switches.put("astral_robe",b.comment("启用万法星袍的效果。").define("astral_robe",true));
  b.pop();
  b.comment("只调整本模组直接结算的效果，不改原版基础伤害、其他模组提供的效果或合成消耗。").push("balance");
  damage = b.comment("额外伤害倍率，包括追击、印记、共鸣及元素伤害。").defineInRange("bonusDamage",1.0,0.0,10.0);
  healing = b.comment("直接治疗倍率，包括替死恢复、仆从和坐骑治疗。替死后至少保留 1 点生命。").defineInRange("healing",1.0,0.1,10.0);
  cooldown = b.comment("技能冷却倍率。不会缩放持续时间、叠层间隔和周期性治疗间隔。").defineInRange("cooldown",1.0,0.1,10.0);
  servants = b.comment("军团意志的生命、攻击、移动速度和击退抗性加成倍率。").defineInRange("servantAttributes",1.0,0.0,5.0);
  b.pop();
  b.comment("限制遗饰额外攻击效果的目标，不改变原版伤害、队伍规则或服务器 PvP 开关。").push("targets");
  pvp = b.comment("允许遗饰额外攻击效果作用于其他玩家。").define("players",true);
  otherPets = b.comment("允许遗饰额外攻击效果作用于其他玩家的仆从和驯服生物。").define("otherPlayerServants",true);
  b.pop();
  b.comment("仅控制遗饰触发反馈，不影响技能判定。").push("feedback");
  sounds = b.comment("播放短促的触发提示音。").define("sounds",true);
  particles = b.comment("显示触发粒子和标记提示。").define("particles",true);
  b.pop();
  SPEC=b.build();
 }
 private static final List<String> ORDER = switches.keySet().stream().sorted().toList();
 private record Profile(long mask,double damage,double healing,double cooldown,double army,
                        boolean pvp,boolean pets,boolean sounds,boolean particles){}
 private static volatile Profile local=new Profile(0,1,1,1,1,true,true,true,true);
 private static volatile Profile active=local;
 private static volatile Set<String> disabled=Set.of();
 static void register(IEventBus bus){
  ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON,SPEC,"goetyrelics-common.toml");
  bus.addListener(Rules::load);
  Codex.channel.registerMessage(1,Profile.class,(v,b)->{
   b.writeLong(v.mask);b.writeDouble(v.damage);b.writeDouble(v.healing);b.writeDouble(v.cooldown);b.writeDouble(v.army);
   b.writeBoolean(v.pvp);b.writeBoolean(v.pets);b.writeBoolean(v.sounds);b.writeBoolean(v.particles);
  },b->new Profile(b.readLong(),b.readDouble(),b.readDouble(),b.readDouble(),b.readDouble(),
                    b.readBoolean(),b.readBoolean(),b.readBoolean(),b.readBoolean()),
  (v,ctx)->{
   var c=ctx.get();
   c.enqueueWork(()->install(v));
   c.setPacketHandled(true);
  },Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
  net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(Rules::login);
 }
 private static void login(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event){
  if(event.getEntity() instanceof net.minecraft.server.level.ServerPlayer p)
   Codex.channel.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(()->p),local);
 }
 // Snapshot on startup. Never change equipped attributes midway through a world.
 private static void load(ModConfigEvent.Loading event){
  if(event.getConfig().getSpec()!=SPEC)return;
  if(ORDER.size()>64)throw new IllegalStateException("Relic mask exhausted");
  long mask=0;
  for(int i=0;i<ORDER.size();i++)if(!switches.get(ORDER.get(i)).get())mask|=1L<<i;
  local=new Profile(mask,damage.get(),healing.get(),cooldown.get(),servants.get(),
                    pvp.get(),otherPets.get(),sounds.get(),particles.get());
  install(local);
 }
 private static void install(Profile next){
  Set<String> off=new HashSet<>();
  for(int i=0;i<ORDER.size();i++)if((next.mask & (1L<<i))!=0)off.add(ORDER.get(i));
  disabled=FusionRules.disabledWithFusions(off);
  active=next;
 }
 @net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid="goetyrelics",value=net.minecraftforge.api.distmarker.Dist.CLIENT)
 public static class Client {
  @net.minecraftforge.eventbus.api.SubscribeEvent
  public static void tooltip(net.minecraftforge.event.entity.player.ItemTooltipEvent event){
   if(blocked(event.getItemStack()))event.getToolTip().add(net.minecraft.network.chat.Component
    .m_237115_("tip.goetyrelics.disabled").m_130940_(net.minecraft.ChatFormatting.RED));
  }
  @net.minecraftforge.eventbus.api.SubscribeEvent
  public static void leave(net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut event){install(local);}
 }
 public static boolean enabled(String key){return !disabled.contains(key);}
 static boolean blocked(ItemStack stack){
  if(disabled.isEmpty())return false;
  var id=ForgeRegistries.ITEMS.getKey(stack.m_41720_());
  return id!=null && id.m_135827_().equals("goetyrelics")&&!enabled(ItemIds.key(id.m_135815_()));
 }
 static boolean allows(Player source, LivingEntity target){
  return allows(source.m_20148_(),target);
 }
 static boolean allows(UUID source,LivingEntity target){
  if(target.m_20148_().equals(source))return true;
  if(target instanceof Player)return active.pvp;
  if(active.pets)return true;
  if(target instanceof IOwned pet && pet.getMasterOwner() instanceof Player owner && !owner.m_20148_().equals(source))return false;
  if(target instanceof OwnableEntity pet){
   UUID id=pet.m_21805_();
   if(id!=null&&!id.equals(source))return false;
  }
  return true;
 }
 static boolean audio(){return active.sounds;}
 static boolean visuals(){return active.particles;}
 static double army(){return active.army;}
 static float damage(float extra){return (float)(extra*active.damage);}
 static float heal(float amount){return (float)(amount*active.healing);}
 static int cd(int ticks){return (int)Math.round(ticks*active.cooldown);}
 private Rules(){}
}

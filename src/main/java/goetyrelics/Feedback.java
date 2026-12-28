package goetyrelics;

import java.util.WeakHashMap;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.registries.ForgeRegistries;

enum Feedback {
 HAND("entity.vex.hurt","soul_fire_flame"),
 PACT("item.totem.use","portal"),
 PRISM("block.amethyst_block.chime","end_rod"),
 BANE("block.enchantment_table.use","enchant"),
 MARK("block.bell.use","crit");

 private final ResourceLocation sound,particle;
 private final WeakHashMap<ServerPlayer,Long> next=new WeakHashMap<>();
 Feedback(String s,String p){
  sound=new ResourceLocation("minecraft",s);
  particle=new ResourceLocation("minecraft",p);
 }
 void trigger(ServerPlayer p,LivingEntity t){
  if(!(t.m_9236_() instanceof ServerLevel level)||(!Rules.audio()&&!Rules.visuals()))return;
  long now=level.m_46467_();
  if(now<next.getOrDefault(p,0L))return;
  next.put(p,now+10);
  if(Rules.audio()){
   var effect=ForgeRegistries.SOUND_EVENTS.getValue(sound);
   if(effect!=null)level.m_5594_(null,t.m_20183_(),effect,SoundSource.PLAYERS,.45f,1.15f);
  }
  if(Rules.visuals()&&ForgeRegistries.PARTICLE_TYPES.getValue(particle) instanceof SimpleParticleType type)
   level.m_8767_(type,t.m_20185_(),t.m_20186_()+t.m_20206_()*.5,t.m_20189_(),9,.22,.3,.22,.025);
 }
}

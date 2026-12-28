package goetyrelics;

import net.minecraft.core.particles.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.registries.ForgeRegistries;
import static net.minecraft.core.particles.ParticleTypes.*;

final class FrostFX {
 private static void sound(LivingEntity t,String key,float pitch){
  if(!Rules.audio())return;
  var sound=ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("minecraft",key));
  if(sound!=null)t.m_9236_().m_5594_(null,t.m_20183_(),sound,SoundSource.PLAYERS,.85f,pitch);
 }
 private static void burst(LivingEntity t,SimpleParticleType type,int n,double speed){
  if(Rules.visuals())((ServerLevel)t.m_9236_()).m_8767_(type,t.m_20185_(),t.m_20186_()+t.m_20206_()*.5,t.m_20189_(),n,.32,.44,.32,speed);
 }
 private static void ring(LivingEntity t,SimpleParticleType type,double radius,double h,int n,double outward,double up){
  if(!Rules.visuals())return;
  var level=(ServerLevel)t.m_9236_();
  for(int i=0;i<n;i++){
   double a=2*Math.PI*i/n+t.f_19797_*.14,x=Math.cos(a),z=Math.sin(a);
   level.m_8767_(type,t.m_20185_()+radius*x,t.m_20186_()+h,t.m_20189_()+radius*z,0,x*outward,up,z*outward,1);
  }
 }
 static void seal(LivingEntity t){
  ring(t,f_175821_,.85,.18,14,0,.13);
  burst(t,f_123810_,10,.035);
  sound(t,"block.amethyst_block.chime",.78f);
 }
 static void rime(LivingEntity t){
  double r=Math.max(.45,t.m_20205_()*.6);
  ring(t,f_175821_,r,.15+t.m_20206_()*.65*(t.f_19797_%20==0?1:.35),6,0,.02);
 }
 static void shatter(LivingEntity t){
  burst(t,f_175821_,30,.26);
  var shards=new BlockParticleOption(f_123794_,net.minecraft.world.level.block.Blocks.f_50568_.m_49966_());
  if(Rules.visuals())((ServerLevel)t.m_9236_()).m_8767_(shards,t.m_20185_(),t.m_20186_()+t.m_20206_()*.5,t.m_20189_(),24,.42,.5,.42,.28);
  ring(t,f_123810_,.4,.85,12,.24,.06);
  sound(t,"block.glass.break",.82f);
 }
 static void melt(LivingEntity t){
  burst(t,f_123759_,14,.14);
  burst(t,f_175821_,20,.17);
  ring(t,f_123744_,.55,.35,22,.26,.06);
  ring(t,f_175834_,1.4,.15,18,.12,.08);
  sound(t,"item.firecharge.use",.73f);
 }
 static void steam(LivingEntity t){
  burst(t,f_123796_,20,.13);
  ring(t,f_123796_,.7,.35,12,.13,.09);
  burst(t,f_175821_,9,.09);
  burst(t,f_175834_,8,.05);
  sound(t,"block.fire.extinguish",1.25f);
 }
}

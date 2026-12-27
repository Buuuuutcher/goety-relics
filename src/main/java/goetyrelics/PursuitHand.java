package goetyrelics;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.registries.*;

/** Short-lived, non-persistent homing entity. The server alone decides contact. */
public final class PursuitHand extends Entity {
 private static final DeferredRegister<EntityType<?>> TYPES=DeferredRegister.create(ForgeRegistries.ENTITY_TYPES,"goetyrelics");
 static final RegistryObject<EntityType<PursuitHand>> HAND=TYPES.register("pursuit",()->
   EntityType.Builder.<PursuitHand>m_20704_(PursuitHand::new,MobCategory.MISC)
    .m_20699_(.6f,.6f).m_20698_().m_20716_().m_20719_()
    .setTrackingRange(6).setUpdateInterval(1).setShouldReceiveVelocityUpdates(false)
    .m_20712_("goetyrelics:pursuit"));
 static void register(IEventBus bus){TYPES.register(bus);}
 static final int WINDUP=8,FADE=5;
 private static final int LIMIT=24;
 private static final byte CONTACT=61;
 private ServerPlayer owner;
 private LivingEntity target;
 private String key;
 private float damage;
 int impact=-1;
 private Vec3 next;

 private PursuitHand(EntityType<? extends PursuitHand> type,Level level){
  super(type,level);
  f_19794_=true; // noPhysics
 }
 static void launch(ServerPlayer p,LivingEntity t,String key,float damage){
  var hand=new PursuitHand(HAND.get(),p.m_9236_());
  hand.owner=p;
  hand.target=t;
  hand.key=key;
  hand.damage=damage;
  Vec3 start=p.m_20191_().m_82399_();
  Vec3 path=t.m_20191_().m_82399_().m_82546_(start);
  // Keep the palm below the eye line, even for point-blank attacks.
  hand.m_146884_(start.m_82549_(path.m_82541_().m_82490_(Math.min(.9,path.m_82553_()*.3))));
  hand.face(path);
  p.m_9236_().m_7967_(hand);
 }
 private void face(Vec3 direction){
  if(direction.f_82479_!=0||direction.f_82481_!=0)
   m_146922_((float)Math.toDegrees(Math.atan2(direction.f_82479_,direction.f_82481_)));
 }
 @Override public void m_8119_(){
  if(m_9236_().m_5776_()){
   // Apply a movement packet over one render interval, without a second homing simulation.
   if(next!=null){m_146884_(next);next=null;}
   return;
  }
  if(impact>=0){
   if(f_19797_-impact>=FADE)m_146870_();
   return;
  }
  if(f_19797_>LIMIT||owner==null||owner.m_213877_()||!owner.m_6084_()||owner.m_5833_()
      ||owner.m_9236_()!=m_9236_()||!Mandate.eligible(owner,target)||!Seven.has(owner,key)){
   m_146870_();
   return;
  }
  Vec3 center=target.m_20191_().m_82399_();
  Vec3 delta=center.m_82546_(m_20182_());
  face(delta);
  // Center the palm on the near side of the body. Limit speed after a dash or teleport.
  double distance=delta.m_82553_();
  double inset=Math.min(.45,Math.min(target.m_20205_(),target.m_20206_())*.42);
  double gap=Math.max(0,distance-inset);
  double step=Math.min(1.5,gap/Math.max(1,WINDUP+1-f_19797_));
  if(step>0)m_146884_(m_20182_().m_82549_(delta.m_82490_(step/distance)));
  if(f_19797_>=WINDUP&&gap<=step+1e-5&&m_20191_().m_82381_(target.m_20191_())){
   impact=f_19797_;
   m_9236_().m_7605_(this,CONTACT);
   Pursuit.strike(this,owner,target,damage);
  }
 }
 @Override public void m_6453_(double x,double y,double z,float yaw,float pitch,int steps,boolean teleport){
  next=new Vec3(x,y,z);
  m_146922_(yaw);
 }
 @Override public void m_7822_(byte event){
  if(event==CONTACT)impact=f_19797_;
  else super.m_7822_(event);
 }
 @Override public Packet<ClientGamePacketListener> m_5654_(){return NetworkHooks.getEntitySpawningPacket(this);}
 @Override protected void m_8097_(){}
 @Override protected void m_7378_(CompoundTag tag){}
 @Override protected void m_7380_(CompoundTag tag){}
}

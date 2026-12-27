package goetyrelics.mixin;
import goetyrelics.Mandate;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.*;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.warden.Warden;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(value=WitherBoss.class,remap=false)
abstract class WitherAim {
 @ModifyVariable(method="m_31454_(II)V",at=@At("HEAD"),argsOnly=true,index=2,remap=false)
 private int moon$head(int id){return Mandate.head((Mob)(Object)this,id);}
}
@Pseudo
@Mixin(targets="com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.The_Harbinger_Entity",remap=false)
abstract class HarbingerAim {
 @ModifyVariable(method="setAlternativeTarget(II)V",at=@At("HEAD"),argsOnly=true,index=2,remap=false,require=0)
 private int moon$head(int id){return Mandate.head((Mob)(Object)this,id);}
}
@Mixin(value=Warden.class,remap=false)
abstract class WardenAim {
 @ModifyVariable(method="m_219459_(Lnet/minecraft/world/entity/LivingEntity;)V",at=@At("HEAD"),argsOnly=true,index=1,remap=false)
 private LivingEntity moon$anger(LivingEntity v){return Mandate.redirect((Mob)(Object)this,v);}
}
@Mixin(value=DragonStrafePlayerPhase.class,remap=false)
abstract class DragonAim extends AbstractDragonPhaseInstance {
 protected DragonAim(EnderDragon d){super(d);}
 @ModifyVariable(method="m_31358_(Lnet/minecraft/world/entity/LivingEntity;)V",at=@At("HEAD"),argsOnly=true,index=1,remap=false)
 private LivingEntity moon$strafe(LivingEntity v){return Mandate.redirect(f_31176_,v);}
}
@Pseudo
@Mixin(targets="twilightforest.entity.boss.HydraHeadContainer",remap=false)
abstract class HydraAim {
 @Shadow(remap=false) @Final private twilightforest.entity.boss.Hydra hydra;
 @ModifyVariable(method="setTargetEntity(Lnet/minecraft/world/entity/Entity;)V",at=@At("HEAD"),argsOnly=true,index=1,remap=false,require=0)
 private Entity moon$head(Entity e){return e instanceof LivingEntity v?Mandate.redirect(hydra,v):e;}
}

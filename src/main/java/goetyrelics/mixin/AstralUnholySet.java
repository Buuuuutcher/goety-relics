package goetyrelics.mixin;

import goetyrelics.Fusion;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// RevelationFix replaces Goety's set check with two independent class-based pair checks.
// Extend only the ordinary pair. Never promote a mixed pair to Apollyon equipment.
@Pseudo
@Mixin(targets="com.mega.revelationfix.util.entity.ATAHelper2",remap=false)
abstract class AstralUnholySet {
 @Inject(method="hasOrdinaryUnholySet(Lnet/minecraft/world/entity/LivingEntity;)Z",
     at=@At("RETURN"),cancellable=true,require=1,remap=false)
 private static void goetyrelics$astralPair(LivingEntity wearer,CallbackInfoReturnable<Boolean> result) {
  if(!result.getReturnValueZ() && wearer instanceof Player
      && Fusion.active(wearer,"astral_crown") && Fusion.active(wearer,"astral_robe")) {
   result.setReturnValue(true);
  }
 }
}

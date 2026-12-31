package goetyrelics.mixin;

import com.Polarice3.Goety.common.events.RobeEvents;
import com.Polarice3.Goety.utils.CuriosFinder;
import goetyrelics.Fusion;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

// Exclude only the penalty check. Never remove debuffs applied by other sources.
@Mixin(value=RobeEvents.class, remap=false)
abstract class AstralServants {
 @Redirect(method="LivingEffects", at=@At(value="INVOKE",
     target="Lcom/Polarice3/Goety/utils/CuriosFinder;hasNamelessCrown(Lnet/minecraft/world/entity/LivingEntity;)Z"),
     require=1)
 private static boolean goetyrelics$penaltyServants(LivingEntity wearer) {
  return CuriosFinder.hasNamelessCrown(wearer)
      && !(wearer instanceof Player && Fusion.active(wearer,"astral_crown"));
 }
}

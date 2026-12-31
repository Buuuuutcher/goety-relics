package goetyrelics.mixin;

import com.Polarice3.Goety.utils.CuriosFinder;
import goetyrelics.Fusion;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=CuriosFinder.class, remap=false)
abstract class AstralFinder {
 // Only type-predicate checks need hooks. Exact item queries (including the
 // amethyst necklace) already use GloveLink. Never change typeStaff or has*Set.
 @Inject(method={"hasFrostCrown","hasWindCrown","hasStormCrown","hasWildCrown",
     "hasNetherCrown","hasAbyssCrown","hasVoidCrown","hasNamelessCrown","hasUnholyHat","hasUndeadCrown"},
     at=@At("RETURN"), cancellable=true, require=10)
 private static void goetyrelics$crown(LivingEntity wearer, CallbackInfoReturnable<Boolean> result) {
  if (!result.getReturnValueZ() && wearer instanceof Player && Fusion.active(wearer,"astral_crown"))
   result.setReturnValue(true);
 }

 @Inject(method={"hasFrostRobes","hasWindyRobes","hasWildRobe","hasNetherRobe",
     "hasAbyssRobes","hasVoidRobe","hasNamelessCape","hasUnholyRobe","hasUndeadCape"},
     at=@At("RETURN"), cancellable=true, require=9)
 private static void goetyrelics$robe(LivingEntity wearer, CallbackInfoReturnable<Boolean> result) {
  if (!result.getReturnValueZ() && wearer instanceof Player && Fusion.active(wearer,"astral_robe"))
   result.setReturnValue(true);
 }
}

package goetyrelics.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import goetyrelics.Fusion;
import goetyrelics.Codex;
@Pseudo
@Mixin(targets="com.mc_xiaoming.GoetyLadder.utils.GLCuriosFinder",remap=false)
abstract class Ladder {
 @Inject(method="hasIllCharm",at=@At("HEAD"),cancellable=true,remap=false,require=1)
 private static void goetyrelics$hasIllCharm(LivingEntity p,CallbackInfoReturnable<Boolean> c){if(Fusion.active(p,"bane"))c.setReturnValue(true);}
 @Inject(method="hasClearCharm",at=@At("HEAD"),cancellable=true,remap=false,require=1)
 private static void goetyrelics$hasClearCharm(LivingEntity p,CallbackInfoReturnable<Boolean> c){if(Fusion.active(p,"bane"))c.setReturnValue(true);}
}

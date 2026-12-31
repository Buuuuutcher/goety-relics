package goetyrelics.mixin;

import com.Polarice3.Goety.common.items.curios.VoidRobeItem;
import com.Polarice3.Goety.utils.CuriosFinder;
import goetyrelics.Fusion;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

// Exclude only the penalty check. Never remove debuffs applied by other sources.
@Mixin(value=VoidRobeItem.class, remap=false)
abstract class AstralWater {
 @Redirect(method="m_6883_", at=@At(value="INVOKE",
     target="Lcom/Polarice3/Goety/utils/CuriosFinder;hasVoidRobe(Lnet/minecraft/world/entity/LivingEntity;)Z"),
     require=1)
 private boolean goetyrelics$penaltyWater(LivingEntity wearer) {
  return CuriosFinder.hasVoidRobe(wearer)
      && !(wearer instanceof Player && Fusion.active(wearer,"astral_robe"));
 }
}

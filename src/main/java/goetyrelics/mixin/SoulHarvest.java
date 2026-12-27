package goetyrelics.mixin;

import com.Polarice3.Goety.utils.SEHelper;
import goetyrelics.Pursuit;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(value=SEHelper.class,remap=false)
abstract class SoulHarvest {
 @Redirect(method="rawHandleKill",require=1,remap=false,
   at=@At(value="INVOKE",target="Lcom/Polarice3/Goety/utils/SEHelper;increaseSouls(Lnet/minecraft/world/entity/player/Player;I)V"))
 private static void goetyrelics$harvest(Player recipient,int amount,LivingEntity killer,LivingEntity victim,int multiplier,DamageSource source){
  SEHelper.increaseSouls(recipient,killer==recipient?Pursuit.reward(recipient,victim,source,amount):amount);
 }
}

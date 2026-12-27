package goetyrelics.mixin;
import com.Polarice3.Goety.api.magic.ISpell;
import com.Polarice3.Goety.init.ModAttributes;
import goetyrelics.Powers;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=ModAttributes.class,remap=false)
abstract class IllPotency {
 @Inject(method="getPotency(Lnet/minecraft/world/entity/LivingEntity;Lcom/Polarice3/Goety/api/magic/ISpell;)I",at=@At("RETURN"),cancellable=true,require=1)
 private static void goetyrelics$potency(LivingEntity caster,ISpell spell,CallbackInfoReturnable<Integer> ci){
  int extra=Powers.banePower(caster,spell);
  if(extra>0)ci.setReturnValue(ci.getReturnValueI()+extra);
 }
}

package goetyrelics.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
@Mixin(value=com.Polarice3.Goety.utils.CuriosFinder.class,remap=false)
abstract class GloveLink {
 @Inject(method="hasCurio(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/Item;)Z",at=@At("RETURN"),cancellable=true,remap=false,require=1)
 private static void goetyrelics$include(LivingEntity owner,Item item,CallbackInfoReturnable<Boolean> response){
  if(!response.getReturnValueZ()&&goetyrelics.GoetyRelics.supplies(owner,item))response.setReturnValue(true);
 }
}


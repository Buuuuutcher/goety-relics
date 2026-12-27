package goetyrelics.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.world.item.ItemStack;
import goetyrelics.Fusion;
@Pseudo
@Mixin(targets="com.qoocies.goeticlegacy.common.item.curios.scroll.NamelessArmorEffects",remap=false)
abstract class NamelessArmor {
 @Inject(method="lambda$authorized$0",at=@At("HEAD"),cancellable=true,remap=false,require=1)
 private static void goetyrelics$book(ItemStack s,CallbackInfoReturnable<Boolean> c){
  if(Fusion.isRequiem(s))c.setReturnValue(true);
 }
}

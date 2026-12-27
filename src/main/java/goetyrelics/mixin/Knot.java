package goetyrelics.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.world.item.ItemStack;
import goetyrelics.Fusion;
@Pseudo
@Mixin(targets="com.qoocies.goeticlegacy.common.item.curios.scroll.KnotScrollEffects",remap=false)
abstract class Knot {
 @Inject(method="lambda$carrier$0",at=@At("HEAD"),cancellable=true,remap=false,require=1)
 private static void goetyrelics$book(ItemStack s,CallbackInfoReturnable<Boolean> c){
  if(Fusion.isRequiem(s))c.setReturnValue(true);
 }
 @Inject(method="lambda$blocksPursuit$1",at=@At("HEAD"),cancellable=true,remap=false,require=1)
 private static void goetyrelics$hunt(ItemStack s,CallbackInfoReturnable<Boolean> c){
  if(Fusion.isRequiem(s))c.setReturnValue(com.qoocies.goeticlegacy.common.item.curios.scroll.KnotScrollItem.pursuitEnabled(s));
 }
}

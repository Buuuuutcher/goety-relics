package goetyrelics.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import goetyrelics.Codex;
@Mixin(value=com.Polarice3.Goety.common.ritual.Ritual.class,remap=false)
abstract class Packs {
 @Inject(method="identify",at=@At("HEAD"),cancellable=true,remap=false,require=1)
 private void goetyrelics$empty(net.minecraft.world.level.Level l,net.minecraft.core.BlockPos pos,Player p,ItemStack stack,CallbackInfoReturnable<Boolean> c){
  var ritual=(com.Polarice3.Goety.common.ritual.Ritual)(Object)this;
  if("goetyrelics:codex".equals(ritual.getRecipe().m_6423_().toString())&&(Codex.full(stack)||ritual.getItemsOnPedestals(l,pos).stream().anyMatch(Codex::full)))c.setReturnValue(false);
 }
}

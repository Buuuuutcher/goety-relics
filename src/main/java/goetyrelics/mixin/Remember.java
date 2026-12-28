package goetyrelics.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import com.Polarice3.Goety.utils.FocusReservation.*;
import com.Polarice3.Goety.utils.TotemFinder;
import com.Polarice3.Goety.common.items.handler.FocusBagItemHandler;
import com.Polarice3.Goety.api.items.magic.IFocus;
import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import goetyrelics.Codex;
@Mixin(value=com.Polarice3.Goety.utils.FocusReservation.class,remap=false)
abstract class Remember {
 // Goety skips bag slot zero. The codex storage menu exposes all 48 slots.
 @Unique private static ItemStack goetyrelics$first(Player p){
  var book=TotemFinder.findBag(p);
  return goetyrelics.Rules.enabled("codex")&&book.m_41720_() instanceof Codex?FocusBagItemHandler.get(book).getStackInSlot(0):ItemStack.f_41583_;
 }
 @Inject(method="collectFocuses",at=@At("RETURN"),require=1)
 private static void goetyrelics$collect(Player p,CallbackInfoReturnable<List<FocusSlot>> ci){
  var first=goetyrelics$first(p);
  if(first.m_41720_() instanceof IFocus)ci.getReturnValue().add(0,new FocusSlot(Source.BAG,0,first));
 }
 @Inject(method="getStackAt",at=@At("HEAD"),cancellable=true,require=1)
 private static void goetyrelics$resolve(Player p,Source source,int index,CallbackInfoReturnable<ItemStack> ci){
  if(source!=Source.BAG||index!=0)return;
  var first=goetyrelics$first(p);
  if(first.m_41720_() instanceof IFocus)ci.setReturnValue(first);
 }
}

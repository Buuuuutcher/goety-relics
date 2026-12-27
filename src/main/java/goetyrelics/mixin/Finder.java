package goetyrelics.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import goetyrelics.Fusion;
@Mixin(value=com.Polarice3.Goety.utils.CuriosFinder.class,remap=false)
abstract class Finder {
 @Inject(method="hasIllusionRobe",at=@At("HEAD"),cancellable=true,remap=false,require=1)
 private static void goetyrelics$hasIllusionRobe(LivingEntity p,CallbackInfoReturnable<Boolean> c){if(Fusion.active(p,"mirror"))c.setReturnValue(true);}
 @Inject(method="hasFrostCrown",at=@At("HEAD"),cancellable=true,remap=false,require=1)
 private static void goetyrelics$hasFrostCrown(LivingEntity p,CallbackInfoReturnable<Boolean> c){if(Fusion.active(p,"prison"))c.setReturnValue(true);}
 @Inject(method="findCurio(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/Item;)Lnet/minecraft/world/item/ItemStack;",at=@At("HEAD"),cancellable=true,remap=false,require=1)
 private static void goetyrelics$mirror(LivingEntity p,net.minecraft.world.item.Item item,CallbackInfoReturnable<ItemStack> c){
  if(item==Fusion.lookup("goety:targeting_monocle")){
   var s=Fusion.worn(p,"mirror");if(!s.m_41619_())c.setReturnValue(s);
  }
 }
 // Goety checks both the exact ring item and its enchantment in loot hooks.
 @Inject(method="findRing",at=@At("HEAD"),cancellable=true,remap=false,require=1)
 private static void goetyrelics$want(Player p,CallbackInfoReturnable<ItemStack> c){
  var ring=Fusion.worn(p,"avarice");
  if(ring.m_41619_())return;
  var view=new ItemStack(Fusion.lookup("goety:ring_of_want"));
  if(ring.m_41783_()!=null)view.m_41751_(ring.m_41783_().m_6426_());
  c.setReturnValue(view);
 }
}

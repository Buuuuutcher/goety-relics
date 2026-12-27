package goetyrelics.mixin;
import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.api.magic.ISpell;
import com.Polarice3.Goety.common.items.magic.DarkWand;
import goetyrelics.Powers;
import net.minecraft.world.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

// Goetic Legacy wraps the three result calls. Observe the stat calculation
// immediately before each result, leaving the wrapped calls untouched.
// Goety 2.5.61.1: MagicResults 0/1 = creative/survival, 2/3 = client visuals.
// Block 0 checks the block, 1 actually casts. Touch has just one stat call.
@Mixin(value=DarkWand.class,remap=false,priority=1200)
abstract class WandResults {
 private static final String GOETYRELICS_STATS="Lcom/Polarice3/Goety/utils/WandUtil;getStats(Lnet/minecraft/world/entity/LivingEntity;Lcom/Polarice3/Goety/api/magic/ISpell;)Lcom/Polarice3/Goety/common/magic/SpellStat;";
 @Inject(method="MagicResults(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;Lcom/Polarice3/Goety/api/magic/ISpell;)V",
  at={@At(value="INVOKE",target=GOETYRELICS_STATS,ordinal=0),@At(value="INVOKE",target=GOETYRELICS_STATS,ordinal=1)},require=0)
 private void goetyrelics$spell(ItemStack wand,Level level,LivingEntity p,ISpell spell,CallbackInfo ci){
  Powers.resolved(p,spell);
 }
 @Inject(method="m_6880_",at={@At(value="INVOKE",target=GOETYRELICS_STATS,ordinal=0)},require=0)
 private void goetyrelics$touch(ItemStack wand,Player p,LivingEntity target,InteractionHand hand,CallbackInfoReturnable<InteractionResult> ci){
  Powers.resolved(p,((IWand)(Object)this).getSpell(wand));
 }
 @Inject(method="m_6225_",at={@At(value="INVOKE",target=GOETYRELICS_STATS,ordinal=1)},require=0)
 private void goetyrelics$block(UseOnContext ctx,CallbackInfoReturnable<InteractionResult> ci){
  Powers.resolved(ctx.m_43723_(),((IWand)(Object)this).getSpell(ctx.m_43722_()));
 }
 @Inject(method="MagicResults(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;Lcom/Polarice3/Goety/api/magic/ISpell;)V",at=@At("RETURN"),require=0)
 private void goetyrelics$endSpell(ItemStack wand,Level level,LivingEntity p,ISpell spell,CallbackInfo ci){
  Powers.endResult(p);
 }
 @Inject(method="m_6880_",at=@At("RETURN"),require=0)
 private void goetyrelics$endTouch(ItemStack wand,Player p,LivingEntity target,InteractionHand hand,CallbackInfoReturnable<InteractionResult> ci){
  Powers.endResult(p);
 }
 @Inject(method="m_6225_",at=@At("RETURN"),require=0)
 private void goetyrelics$endBlock(UseOnContext ctx,CallbackInfoReturnable<InteractionResult> ci){
  Powers.endResult(ctx.m_43723_());
 }
}

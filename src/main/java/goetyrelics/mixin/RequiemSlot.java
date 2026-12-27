package goetyrelics.mixin;

import com.qoocies.goeticlegacy.common.item.effect.ItemEffectContext;
import com.qoocies.goeticlegacy.common.item.effect.ItemEffectQuery;
import goetyrelics.Fusion;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Legacy queries one slot family before it runs the scroll's item predicate. */
@Pseudo
@Mixin(targets="com.qoocies.goeticlegacy.common.item.effect.ItemEffectQuery", remap=false)
abstract class RequiemSlot {
    @Inject(method="curio(Lnet/minecraft/world/entity/player/Player;Ljava/lang/String;Ljava/util/function/Predicate;)Ljava/util/Optional;",
            at=@At("RETURN"), cancellable=true, require=1)
    private static void goetyrelics$universalSlot(Player player, String slot, Predicate<ItemStack> matches,
                                                 CallbackInfoReturnable<Optional<ItemEffectContext>> result) {
        if (!"goeticlegacy_scroll".equals(slot) || result.getReturnValue().isPresent()) return;

        // The "curio" lookup cannot re-enter the scroll branch. Keep Legacy's availability
        // checks, the original equipped stack and each effect's own on/off conditions.
        var fallback = ItemEffectQuery.curio(player, "curio", stack -> Fusion.isRequiem(stack) && matches.test(stack));
        if (fallback.isPresent()) result.setReturnValue(fallback);
    }
}

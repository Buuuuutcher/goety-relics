package goetyrelics.mixin;

import com.qoocies.goeticlegacy.common.item.curios.JadeAmuletItem;
import com.qoocies.goeticlegacy.common.item.curios.RubyRingItem;
import com.qoocies.goeticlegacy.registries.ModItems;
import com.qoocies.goeticlegacy.utils.query.CuriosHelper;
import com.qoocies.goeticlegacy.utils.query.RobeUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.api.CuriosApi;

/** Legacy's enchantment handlers only receive stacks from named equipment slots. */
@Pseudo
@Mixin(targets = "com.qoocies.goeticlegacy.utils.query.CuriosHelper", remap = false)
abstract class LegacyEquipment {
    @Unique
    private static void goetyrelics$includeUniversal(LivingEntity wearer,
            CallbackInfoReturnable<List<ItemStack>> result, Predicate<ItemStack> accepts) {
        var inventory = CuriosApi.getCuriosInventory(wearer).resolve().orElse(null);
        if (inventory == null) return;
        var universal = inventory.getCurios().get("curio");
        if (universal == null) return;

        // Inspect functional slots only. Preserve the original stacks, including
        // their enchantments, and never count an already returned stack twice.
        var slots = universal.getStacks();
        List<ItemStack> original = result.getReturnValue();
        List<ItemStack> combined = null;
        for (int i = 0; i < slots.getSlots(); i++) {
            var stack = slots.getStackInSlot(i);
            if (stack.m_41619_() || !accepts.test(stack)) continue;
            if (combined == null) combined = new ArrayList<>(original);
            if (!combined.contains(stack)) combined.add(stack);
        }
        if (combined != null && combined.size() != original.size()) result.setReturnValue(combined);
    }

    // Rings and amulets are narrowed by Legacy's enchantment handlers downstream.
    @Inject(method = "getEquippedRings", at = @At("TAIL"), cancellable = true, require = 0)
    private static void goetyrelics$rings(LivingEntity wearer, CallbackInfoReturnable<List<ItemStack>> result) {
        goetyrelics$includeUniversal(wearer, result, stack -> stack.m_41720_() instanceof RubyRingItem);
    }

    @Inject(method = "getEquippedAmulets", at = @At("TAIL"), cancellable = true, require = 0)
    private static void goetyrelics$amulets(LivingEntity wearer, CallbackInfoReturnable<List<ItemStack>> result) {
        goetyrelics$includeUniversal(wearer, result, stack -> stack.m_41720_() instanceof JadeAmuletItem);
    }

    @Inject(method = "getEquippedCrowns", at = @At("TAIL"), cancellable = true, require = 0)
    private static void goetyrelics$crowns(LivingEntity wearer, CallbackInfoReturnable<List<ItemStack>> result) {
        goetyrelics$includeUniversal(wearer, result, stack -> stack.m_204117_(CuriosHelper.CROWNS_TAG)
                || stack.m_204117_(CuriosHelper.WITCH_HAT_TAG) || stack.m_150930_(ModItems.SAGE_LAUREL.get()));
    }

    @Inject(method = "getEquippedRobes", at = @At("TAIL"), cancellable = true, require = 0)
    private static void goetyrelics$robes(LivingEntity wearer, CallbackInfoReturnable<List<ItemStack>> result) {
        goetyrelics$includeUniversal(wearer, result, RobeUtils::isRobe);
    }
}

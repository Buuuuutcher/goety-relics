package goetyrelics;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.enchantment.Enchantment;
import static net.minecraft.world.item.enchantment.Enchantments.*;

/** Prefer combat effects. Test applicability even for modded weapons and armor. */
final class Arsenal {
    private static final List<Enchantment> ARMOR = List.of(
        f_44965_, f_44966_, f_44968_, f_44969_, // protection, fire, blast, projectile
        f_44967_, f_44972_, f_44973_);           // feather falling, thorns, depth strider
    private static final List<Enchantment> WEAPONS = List.of(
        f_44977_, f_44978_, f_44980_, f_44981_, // sharpness, smite, knockback, fire aspect
        f_44988_, f_44989_, f_44990_,           // power, punch, flame
        f_44959_, f_44960_, f_44961_,           // multishot, quick charge, piercing
        f_44956_);                               // impaling

    static void apply(ItemStack stack, EquipmentSlot slot, int rank, RandomSource rng) {
        var bonus = Mustering.bonus(rank, rng.m_188503_(100));
        if (bonus == Mustering.Bonus.NONE) return;
        var pool = slot == EquipmentSlot.MAINHAND || slot == EquipmentSlot.OFFHAND ? WEAPONS : ARMOR;
        var options = new ArrayList<Enchantment>();
        for (var effect : pool) {
            if (effect.m_6081_(stack)) options.add(effect);
        }
        // Zombies sometimes receive a shovel instead of a sword.
        if (options.isEmpty() && pool == WEAPONS) {
            if (stack.m_41720_() instanceof DiggerItem && f_44984_.m_6081_(stack))
                options.add(f_44984_); // efficiency
            if (stack.m_41720_() instanceof ShieldItem && f_44986_.m_6081_(stack))
                options.add(f_44986_);
        }
        if (options.isEmpty()) return;
        int level = 1;
        if (bonus == Mustering.Bonus.LEVEL_TWO && options.stream().anyMatch(e -> e.m_6586_() >= 2)) {
            options.removeIf(e -> e.m_6586_() < 2);
            level = 2;
        }
        var first = options.get(rng.m_188503_(options.size()));
        if (bonus == Mustering.Bonus.PAIR) {
            options.removeIf(e -> first == e || !first.m_44695_(e));
            // Axes and tridents can have only one compatible combat choice.
            if (options.isEmpty() && first != f_44986_ && f_44986_.m_6081_(stack) && first.m_44695_(f_44986_))
                options.add(f_44986_); // unbreaking
            if (!options.isEmpty()) stack.m_41663_(options.get(rng.m_188503_(options.size())), 1);
        }
        stack.m_41663_(first, level);
    }

    private Arsenal() {}
}

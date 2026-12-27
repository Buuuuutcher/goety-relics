package goetyrelics;

import com.Polarice3.Goety.common.entities.ally.Summoned;
import com.Polarice3.Goety.common.entities.ally.illager.AbstractIllagerServant;
import com.Polarice3.Goety.common.entities.ally.undead.zombie.ZombieServant;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

public final class Recruitment {
    private static final ResourceLocation INVUL = new ResourceLocation("goeticlegacy","servant_invul_reduction");
    private static final String FOCUS = "goetyrelics:focus_servant", RITUAL = "goetyrelics:ritual_servant";
    // Conversion can issue armor before the new raider has an owner. Use the trainee's
    // original owner only for the exact spawnArmor invocation on the converted entity.
    private record Training(AbstractIllagerServant mob, int rank) {}
    private static final ThreadLocal<Training> TRAINING = new ThreadLocal<>();

    private static int rank(LivingEntity owner) {
        if (!(owner instanceof ServerPlayer player)) return 0;
        if (Seven.has(player,"mandate")) return Mustering.MANDATE;
        if (Seven.has(player,"legion")) return Mustering.STANDARD;
        return Seven.has(player,"muster") ? Mustering.SIGNET : 0;
    }

    public static void train(AbstractIllagerServant mob, RandomSource rng, LivingEntity owner) {
        Training prev = TRAINING.get();
        TRAINING.set(new Training(mob, rank(owner)));
        try { mob.spawnArmor(rng); }
        finally { if (prev == null) TRAINING.remove(); else TRAINING.set(prev); }
    }

    // A transient receipt for this spawn, never serialized. Vanilla's own enchants and
    // subclass weapons (e.g. skeleton bows) are assigned after Summoned.spawnArmor.
    public record Issue(int rank, int threshold, int emptySlots, boolean training) {}
    public interface Carrier {
        Issue goetyrelics$takeIssue(boolean training);
    }
    public static Issue begin(Summoned mob) {
        Training training = mob instanceof AbstractIllagerServant ? TRAINING.get() : null;
        boolean trained = training != null && training.mob() == mob;
        LivingEntity owner = mob.getTrueOwner();
        int tier = trained ? training.rank() : rank(owner);
        if (tier == 0) return null;
        int empty = 0;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (mob.m_6844_(slot).m_41619_()) empty |= 1 << slot.ordinal();
        }
        double luck = owner == null ? 0 : owner.m_21133_(Attributes.f_22286_);
        return new Issue(tier, Mustering.upgradeThreshold(tier,owner != null,luck), empty, trained);
    }
    public static int armor(Summoned mob, Issue issue, int original) {
        if (issue == null || original >= 4) return original;
        return Mustering.armor(original,issue.threshold(),mob.m_217043_().m_188503_(Mustering.SCALE));
    }

    static void finish(Summoned mob, boolean trained) {
        if (!(mob instanceof Carrier carrier)) return;
        Issue issue = carrier.goetyrelics$takeIssue(trained);
        if (issue == null || issue.rank() < Mustering.STANDARD) return;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if ((issue.emptySlots() & (1 << slot.ordinal())) == 0) continue;
            ItemStack stack = mob.m_6844_(slot);
            if (stack.m_41619_() || stack.m_41793_() || !stack.getAllEnchantments().isEmpty()) continue;
            Arsenal.apply(stack, slot, issue.rank(), mob.m_217043_());
        }
    }

    static void converted(net.minecraftforge.event.entity.living.LivingConversionEvent.Post event) {
        if (event.getOutcome() instanceof AbstractIllagerServant mob && !mob.m_9236_().m_5776_())
            finish(mob, true);
    }

    public static void arm(Summoned mob, RandomSource rng) {
        // Skeleton archers and specialist variants already issue their own weapons.
        if (!(mob instanceof ZombieServant zombie) || !zombie.canHaveWeapon()
                || !mob.m_6844_(EquipmentSlot.MAINHAND).m_41619_() || !mob.canSpawnArmor()) return;
        int rank = rank(mob.getTrueOwner());
        if (rank == 0 || !Mustering.offerWeapon(rank,true,rng.m_188503_(100))) return;
        String material = rng.m_188503_(100) < Mustering.diamond(rank) ? "diamond" : "iron";
        var weapon = ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft",material+"_sword"));
        if (weapon == null) return;
        mob.m_8061_(EquipmentSlot.MAINHAND,new ItemStack(weapon));
        mob.m_21409_(EquipmentSlot.MAINHAND,0F);
    }

    static boolean hasReduction() {
        return ModList.get().isLoaded("goeticlegacy") && ForgeRegistries.ATTRIBUTES.containsKey(INVUL);
    }
    static Multimap<Attribute,AttributeModifier> modifiers(UUID slot) {
        if (!hasReduction()) return ImmutableMultimap.of();
        var attribute = ForgeRegistries.ATTRIBUTES.getValue(INVUL);
        return ImmutableMultimap.of(attribute,new AttributeModifier(slot,"goetyrelics.recruitment",
                Mustering.FRAMES,AttributeModifier.Operation.ADDITION));
    }

    public static void ritual(LivingEntity entity) {
        if (entity instanceof Summoned mob) {
            var tag = mob.getPersistentData();
            tag.m_128379_(RITUAL,true);
            tag.m_128473_(FOCUS);
        }
    }
    static void focus(Summoned mob) {
        var tag = mob.getPersistentData();
        if (!tag.m_128471_(RITUAL)) tag.m_128379_(FOCUS,true);
    }
    static boolean eligible(Summoned mob) {
        var tag = mob.getPersistentData();
        return Mustering.sacrifice(tag.m_128471_(FOCUS),tag.m_128471_(RITUAL),mob.m_8077_());
    }
    private Recruitment() {}
}

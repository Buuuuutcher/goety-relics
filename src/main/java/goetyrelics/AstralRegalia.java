package goetyrelics;

import com.Polarice3.Goety.common.items.ModItems;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import java.util.UUID;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;

/** Only equipped pieces supply powers. Goety still owns spell, servant and set logic. */
final class AstralRegalia extends Seven {
 private final boolean crown;

 AstralRegalia(String key) {
  super(key, java.util.stream.IntStream.range(0, key.equals("astral_crown") ? 5 : 11)
      .mapToObj(i -> "tip.goetyrelics." + key + "." + i).toArray(String[]::new));
  crown = key.equals("astral_crown");
 }

 @Override public net.minecraft.world.item.Rarity m_41460_(ItemStack stack) {
  return net.minecraft.world.item.Rarity.EPIC;
 }

 @Override public Multimap<Attribute,AttributeModifier> getAttributeModifiers(
     SlotContext ctx, UUID id, ItemStack stack) {
  if (!Rules.enabled(k)) return ImmutableMultimap.of();
  // One crown's armor, one robe's swim speed. Never multiply shared UUIDs.
  return (crown ? ModItems.FROST_CROWN : ModItems.ABYSS_ROBE).get()
      .getAttributeModifiers(ctx, id, stack);
 }

 @Override public boolean isEnderMask(ItemStack stack, Player player, EnderMan enderman) {
  return crown && Rules.enabled(k);
 }

 @Override public boolean makesPiglinsNeutral(SlotContext ctx, ItemStack stack) {
  return Rules.enabled(k);
 }

 @Override public boolean canWalkOnPowderedSnow(ItemStack stack, LivingEntity entity) {
  return !crown && Rules.enabled(k);
 }

 @Override public void curioTick(SlotContext ctx, ItemStack stack) {
  if (!Rules.enabled(k) || ctx.cosmetic() || !(ctx.entity() instanceof Player p)) return;
  var level = p.m_9236_();
  // Goety 2.5.62.2 implements these passives in inventoryTick. These methods
  // use the item receiver and wearer, and do not store state on the stack.
  if (crown) {
   ModItems.UNHOLY_HAT.get().m_6883_(stack,level,p,-1,false);
   return;
  }
  ModItems.UNHOLY_ROBE.get().m_6883_(stack,level,p,-1,false);
  ModItems.FROST_ROBE.get().m_6883_(stack,level,p,-1,false);
  ModItems.WILD_ROBE.get().m_6883_(stack,level,p,-1,false);
  // The Unholy Robe extinguishes fire outright, superseding Nether fire decay.
  // Only keep Void Touched protection. Do not run the water penalty.
  if (!level.f_46443_) {
   var effect = com.Polarice3.Goety.common.effects.GoetyEffects.VOID_TOUCHED.get();
   if (p.m_21023_(effect)) p.m_21195_(effect);
  }
  // Storm and Wind share WindyRobeItem. Tick once to avoid double soul costs.
  ModItems.STORM_ROBE.get().m_6883_(stack,level,p,-1,false);
 }
}

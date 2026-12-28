package goetyrelics;

import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraftforge.registries.ForgeRegistries;
import com.Polarice3.Goety.init.ModAttributes;

/** Flat bonuses are live attributes. Damage is scaled separately, once per hit. */
final class Hybrid {
 private static final UUID SPELL=UUID.fromString("a16ac1c9-9f76-4a5d-821a-051710908646");
 private static final UUID SUMMON=UUID.fromString("856d4831-ccd7-4ee7-b6b2-5683efb5d83b");
 private static final ResourceLocation AWAKEN=new ResourceLocation("goetyawaken","summon_potency");
 private static final boolean awakened=net.minecraftforge.fml.ModList.get().isLoaded("goetyawaken");
 static int tiers(int count){return (count+1)/2;}
 static float multiplier(int count){return 1+Rules.damage(.10f*count);}
 private static void set(ServerPlayer p,Attribute attribute,UUID id,int amount){
  if(attribute==null)return;
  var instance=p.m_21051_(attribute);
  if(instance==null)return;
  var old=instance.m_22111_(id);
  if(old!=null){
   if(old.m_22218_()==amount)return;
   instance.m_22120_(id);
  }
  if(amount>0)instance.m_22118_(new AttributeModifier(id,"goetyrelics.hybrid",amount,AttributeModifier.Operation.ADDITION));
 }
 record Levels(int prism, int yin, int yang) {
  private static final Levels NONE = new Levels(0, 0, 0);
 }

 static int prismLevel(ServerPlayer player, Seven.State state, long now) {
  return state != null && state.chain > now && state.steps > 0 && Seven.has(player, "prism")
    ? state.steps : 0;
 }

 // Casts can resolve between the last tick and the HUD refresh. Both paths
 // must use the same expiry and equipment rules, including removals.
 static Levels refresh(ServerPlayer player, Seven.State state, Powers.Status status, long now) {
  if (state == null && status == null) return Levels.NONE;
  int prism = prismLevel(player, state, now);
  boolean balance = status != null && (status.spellUntil > now || status.petUntil > now)
    && Seven.has(player, "balance");
  int yin = balance && status.spellUntil > now ? status.spells : 0;
  int yang = balance && status.petUntil > now ? status.pets : 0;
  set(player, ModAttributes.SPELL_POTENCY.get(), SPELL, prism + tiers(yang));
  if (awakened) set(player, ForgeRegistries.ATTRIBUTES.getValue(AWAKEN), SUMMON, tiers(yin));
  return prism == 0 && yin == 0 && yang == 0 ? Levels.NONE : new Levels(prism, yin, yang);
 }
}

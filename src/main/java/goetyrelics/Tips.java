package goetyrelics;

import com.Polarice3.Goety.config.ItemConfig;
import java.math.BigDecimal;
import java.math.RoundingMode;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

final class Tips {
 static String number(double value){
  return BigDecimal.valueOf(value).setScale(3,RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
 }
 static Component text(String key,Object... supplied){
  Object[] args=switch(key){
   case "tip.goetyrelics.astral_robe.5" -> new Object[]{ItemConfig.FrostRobeResistance.get()+"%",ItemConfig.StormRobeResistance.get()+"%"};
   case "tip.goetyrelics.astral_robe.8" -> new Object[]{ItemConfig.VoidRobeTeleportChance.get()+"%"};
   case "tip.goetyrelics.astral_crown.2" -> new Object[]{ItemConfig.UnholyHatNetherResistance.get()+"%"};
   case "tip.goetyrelics.mirror.1" -> new Object[]{number(Rules.cd(120)/20d)};
   case "tip.goetyrelics.supper.2" -> new Object[]{number(Rules.heal(4f))};
   case "tip.goetyrelics.balance.2" -> new Object[]{number(Rules.damage(10f))+"%"};
   case "tip.goetyrelics.balance.3" -> new Object[]{number(Rules.damage(10f))+"%"};
   case "tip.goetyrelics.balance.4" -> new Object[]{number(Rules.damage(10f))+"%"};
   case "tip.goetyrelics.balance.7" -> new Object[]{number(Rules.heal(10f))+"%",number(Rules.cd(400)/20d)};
   case "tip.goetyrelics.bane.3" -> new Object[]{number(Rules.damage(10f))+"%"};
   case "tip.goetyrelics.prison.2" -> new Object[]{number(Rules.damage(25f))+"%",number(Rules.cd(40)/20d)};
   case "tip.goetyrelics.prison.3" -> new Object[]{number(Rules.cd(200)/20d)};
   case "tip.goetyrelics.prison.4" -> new Object[]{number(Rules.damage(25f))+"%"};
   case "tip.goetyrelics.prison.5" -> new Object[]{number(Rules.damage(35f))+"%",number(Rules.damage(50f))+"%",number(Rules.damage(60f))+"%"};
   case "tip.goetyrelics.recruit.kill" -> new Object[]{number(Rules.heal(2f))};
   case "tip.goetyrelics.drum.1" -> new Object[]{number(Rules.damage(15f))+"%"};
   case "tip.goetyrelics.pact.1" -> new Object[]{number(Rules.heal(30f))+"%",number(Rules.cd(2400)/20d)};
   case "tip.goetyrelics.flute.1" -> new Object[]{number(Rules.cd(400)/20d)};
   case "tip.goetyrelics.prism.0" -> new Object[]{number(Rules.damage(10f))+"%"};
   case "tip.goetyrelics.ember.1" -> new Object[]{number(Rules.damage(25f))+"%",number(Rules.cd(40)/20d)};
   case "tip.goetyrelics.heart.2" -> new Object[]{number(Rules.heal(0.5f)),"5%"};
   case "tip.goetyrelics.reins.1" -> new Object[]{number(Rules.heal(2f))};
   case "tip.goetyrelics.mandate.2" -> new Object[]{number(Rules.army()*20)+"%",number(Rules.army()*15)+"%"};
   case "tip.goetyrelics.mandate.3" -> new Object[]{number(Rules.army()*15)+"%",number(Rules.army()*30)+"%"};
   case "tip.goetyrelics.mandate.4" -> new Object[]{number(Rules.heal(3f))};
   case "tip.goetyrelics.mandate.5" -> new Object[]{number(Rules.heal(1f)),number(Rules.cd(20)/20d)};
   case "tip.goetyrelics.mandate.7" -> new Object[]{number(Rules.damage(10f))+"%"};
   case "info.goetyrelics.claw" -> new Object[]{number(Rules.damage(50f))+"%"};
   case "info.goetyrelics.grasp" -> new Object[]{number(Rules.damage(75f))+"%"};
   default -> supplied;
  };
  for(int i=0;i<args.length;i++)
   args[i]=Component.m_237113_(String.valueOf(args[i])).m_130940_(ChatFormatting.GOLD);
  return Component.m_237110_(key,args).m_130940_(ChatFormatting.DARK_PURPLE);
 }
 private Tips(){}
}

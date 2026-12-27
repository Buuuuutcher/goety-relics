package goetyrelics.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.world.entity.*;
@Pseudo
@Mixin(targets="com.mega.revelationfix.common.mechanic.Frostbite",remap=false)
abstract class FrostLink {
 @Shadow(remap=false) public static boolean isFrozen(LivingEntity target){throw new AssertionError();}
 @Shadow(remap=false) public static boolean isBoss(LivingEntity target){throw new AssertionError();}
 @Inject(method="add",at=@At("RETURN"),remap=false,require=1)
 private static void goetyrelics$freeze(LivingEntity t,Entity source,float amount,boolean forced,CallbackInfo ci){
  if(amount>0&&!t.m_9236_().m_5776_()&&isFrozen(t))goetyrelics.Powers.seal(t,source,isBoss(t));
 }
}

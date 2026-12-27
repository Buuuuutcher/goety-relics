package goetyrelics.mixin;

import com.Polarice3.Goety.common.entities.ally.illager.*;
import goetyrelics.Recruitment;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(value=Neollager.class,remap=false)
abstract class TrainingArmor {
    @Redirect(method="m_21406_(Lnet/minecraft/world/entity/EntityType;Z)Lnet/minecraft/world/entity/Mob;",require=1,
        at=@At(value="INVOKE",target="Lcom/Polarice3/Goety/common/entities/ally/illager/AbstractIllagerServant;spawnArmor(Lnet/minecraft/util/RandomSource;)V"))
    private void goetyrelics$training(AbstractIllagerServant trained,RandomSource random) {
        Recruitment.train(trained,random,((Neollager)(Object)this).getTrueOwner());
    }
}

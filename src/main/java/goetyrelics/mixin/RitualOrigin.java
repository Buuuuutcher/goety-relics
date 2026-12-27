package goetyrelics.mixin;

import com.Polarice3.Goety.common.blocks.entities.DarkAltarBlockEntity;
import com.Polarice3.Goety.common.ritual.Ritual;
import goetyrelics.Recruitment;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=Ritual.class,remap=false)
abstract class RitualOrigin {
    @Inject(method="prepareLivingEntityForSpawn",at=@At("HEAD"),require=1)
    private void goetyrelics$ritual(LivingEntity entity,Level level,BlockPos pos,DarkAltarBlockEntity altar,
            Player player,boolean tame,CallbackInfo ci) {
        Recruitment.ritual(entity);
    }
}

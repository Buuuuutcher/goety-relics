package goetyrelics.mixin;

import com.Polarice3.Goety.common.entities.ally.Summoned;
import goetyrelics.Recruitment;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=Summoned.class,remap=false)
abstract class ForgeEquipment implements Recruitment.Carrier {
    @Unique private Recruitment.Issue goetyrelics$issue;

    @Inject(method="spawnArmor(Lnet/minecraft/util/RandomSource;)V", at=@At("HEAD"), require=1)
    private void goetyrelics$begin(RandomSource random, CallbackInfo ci) {
        goetyrelics$issue = Recruitment.begin((Summoned)(Object)this);
    }

    @Override
    public Recruitment.Issue goetyrelics$takeIssue(boolean training) {
        Recruitment.Issue issued = goetyrelics$issue;
        if (issued == null || issued.training() != training) return null;
        goetyrelics$issue = null;
        return issued;
    }
    // Keep Goety's slot checks, equipment assignment, drop chances and subclass rules.
    @ModifyArg(method="spawnArmor(Lnet/minecraft/util/RandomSource;)V", index=1, require=1,
        at=@At(value="INVOKE",target="Lcom/Polarice3/Goety/common/entities/ally/Summoned;m_21412_(Lnet/minecraft/world/entity/EquipmentSlot;I)Lnet/minecraft/world/item/Item;"))
    private int goetyrelics$tier(int original) {
        return Recruitment.armor((Summoned)(Object)this,goetyrelics$issue,original);
    }
    @Inject(method="m_213945_(Lnet/minecraft/util/RandomSource;Lnet/minecraft/world/DifficultyInstance;)V",
        at=@At("RETURN"),require=1)
    private void goetyrelics$weapons(RandomSource random,DifficultyInstance difficulty,CallbackInfo ci) {
        Recruitment.arm((Summoned)(Object)this,random);
    }
}

package goetyrelics.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import goetyrelics.Codex;
@Mixin(value=com.Polarice3.Goety.common.network.client.CBagKeyPacket.class,remap=false)
abstract class BagKey {
 @Inject(method="lambda$consume$3",at=@At("HEAD"),cancellable=true,remap=false,require=1)
 private static void goetyrelics$open(java.util.function.Supplier<net.minecraftforge.network.NetworkEvent.Context> ctx,CallbackInfo c){
  var p=ctx.get().getSender();
  if(p!=null&&Codex.open(p,com.Polarice3.Goety.utils.TotemFinder.findBag(p)))c.cancel();
 }
}

package goetyrelics.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import goetyrelics.Powers;

@Mixin(value=ServerGamePacketListenerImpl.class,remap=false)
abstract class HoverMovement {
 @Shadow public ServerPlayer f_9743_;
 @Shadow private int f_9737_;
 // Only count floating ticks outside the server-authorized, paid hover.
 @Inject(method="m_9933_",at=@At("HEAD"),require=1)
 private void goetyrelics$hover(CallbackInfo ci){
  if(Powers.holdingAltitude(f_9743_))f_9737_=0;
 }
}

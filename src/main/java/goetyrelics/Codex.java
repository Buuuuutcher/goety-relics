package goetyrelics;
import java.util.*;
import java.util.function.Supplier;
import com.Polarice3.Goety.common.items.magic.FocusPack;
import com.Polarice3.Goety.common.items.handler.FocusBagItemHandler;
import com.Polarice3.Goety.common.items.capability.FocusBagItemCapability;
import com.Polarice3.Goety.utils.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.level.Level;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.items.*;
import net.minecraftforge.network.*;
import net.minecraftforge.registries.*;

public final class Codex extends FocusPack {
  @Override public Rarity m_41460_(ItemStack s){return FusionStyle.rarity(this,super.m_41460_(s));}
 static final DeferredRegister<MenuType<?>> menus=DeferredRegister.create(ForgeRegistries.MENU_TYPES,"goetyrelics");
 static final RegistryObject<MenuType<Page>> type=menus.register("codex",()->IForgeMenuType.create((id,inv,b)->new Page(id,inv,ItemStack.f_41583_)));
 static final net.minecraftforge.network.simple.SimpleChannel channel=NetworkRegistry.newSimpleChannel(new ResourceLocation("goetyrelics","actions"),()->"astral-3","astral-3"::equals,"astral-3"::equals);
 record Action(int key,int value){}
 static void init(net.minecraftforge.eventbus.api.IEventBus bus){
  menus.register(bus);
  channel.registerMessage(0,Action.class,(a,b)->{b.writeInt(a.key);b.writeInt(a.value);},b->new Action(b.readInt(),b.readInt()),Codex::handle,Optional.of(NetworkDirection.PLAY_TO_SERVER));
 }
 static void handle(Action a,Supplier<NetworkEvent.Context> sup){
  var ctx=sup.get();var p=ctx.getSender();ctx.setPacketHandled(true);
  if(p!=null)ctx.enqueueWork(()->{
   if(a.key==10){Powers.lock(p,a.value);return;}
   if(a.key!=11||a.value<0||a.value>3)return;
   var book=Fusion.worn(p,"codex");
   if(book.m_41619_()||TotemFinder.findBag(p)!=book)return;
   var tag=book.m_41784_();
   tag.m_128379_("WheelAll",a.value==0);
   if(a.value>0)tag.m_128405_("Group",a.value-1);
  });
 }
 public static void selectTab(int tab){channel.sendToServer(new Action(11,tab));}
 static String ref(CompoundTag tag,int key){return "Shortcut"+(8*tag.m_128451_("Group")+key);}
 static void group(Player p,ItemStack book){
  var tag=book.m_41784_();int g=(tag.m_128451_("Group")+1)%3;
  tag.m_128379_("WheelAll",false);tag.m_128405_("Group",g);p.m_5661_(Component.m_237110_("message.goetyrelics.codex",g+1),true);
 }
 @Override public ICapabilityProvider initCapabilities(ItemStack s,CompoundTag n){return new FocusBagItemCapability(s,48);}
 @Override public void m_7373_(ItemStack s,Level l,List<Component> t,TooltipFlag f){Fusion.tip("codex",s,t);}
 public static boolean full(ItemStack s){
  if(!Fusion.id(s).equals("goety:focus_pack"))return false;
  var h=FocusBagItemHandler.get(s);
  for(int i=0;i<h.getSlots();i++)if(!h.getStackInSlot(i).m_41619_())return true;
  return false;
 }
 public static boolean open(ServerPlayer p,ItemStack s){
  if(!(s.m_41720_() instanceof Codex))return false;
  NetworkHooks.openScreen(p,new SimpleMenuProvider((id,inv,user)->new Page(id,inv,s),s.m_41786_()));
  return true;
 }
 @Override public InteractionResultHolder<ItemStack> m_7203_(Level l,Player p,InteractionHand h){
  var s=p.m_21120_(h);if(p instanceof ServerPlayer sp)open(sp,s);
  return InteractionResultHolder.m_19092_(s,l.m_5776_());
 }
 static final class Page extends AbstractContainerMenu {
  final ItemStack book;
  final SimpleContainerData data=new SimpleContainerData(9);
  final IItemHandler handler;
  Page(int id,Inventory inv,ItemStack s){
   super(type.get(),id);book=s;
   handler=s.m_41619_()?new ItemStackHandler(48):FocusBagItemHandler.get(s);
   for(int i=0;i<48;i++)m_38897_(new SlotItemHandler(handler,i,9+i%12*18,20+i/12*18){
    @Override public boolean m_8010_(Player p){return !FocusReservation.isReserved(m_7993_());}
    @Override public boolean m_5857_(ItemStack t){return Rules.enabled("codex")&&t.m_41720_() instanceof com.Polarice3.Goety.api.items.magic.IFocus&&!FocusReservation.isReserved(t)&&super.m_5857_(t);}
    @Override public int m_6641_(){return 1;}
   });
   for(int i=0;i<36;i++)m_38897_(new Slot(inv,(i+9)%36,36+i%9*18,i>=27?181:123+i/9*18){
    @Override public boolean m_8010_(Player p){return m_7993_()!=book&&!FocusReservation.isReserved(m_7993_());}
   });
   m_38884_(data);refresh();
   // Vanilla already detects changes in every slot. Only a vacated focus
   // slot can invalidate an existing shortcut, including external removals.
   if(!book.m_41619_())m_38893_(new net.minecraft.world.inventory.ContainerListener(){
    public void m_7934_(AbstractContainerMenu menu,int index,ItemStack stack){
     if(index<48&&stack.m_41619_())refresh();
    }
    public void m_142153_(AbstractContainerMenu menu,int key,int value){}
   });
  }
  void refresh(){
   if(book.m_41619_())return;
   var t=book.m_41784_();data.m_8050_(8,t.m_128451_("Group"));
   for(int i=0;i<24;i++){
    String k="Shortcut"+i;int n=t.m_128451_(k);
    if(n>0&&(n>48||handler.getStackInSlot(n-1).m_41619_()))t.m_128473_(k);
   }
   for(int i=0;i<8;i++)data.m_8050_(i,t.m_128451_(ref(t,i)));
  }
  @Override public void m_38946_(){
   if(!book.m_41619_()&&data.m_6413_(8)!=book.m_41784_().m_128451_("Group"))refresh();
   super.m_38946_();
  }
  @Override public boolean m_6875_(Player p){
   if(book.m_41619_())return p.m_9236_().m_5776_();
   if(Fusion.worn(p,"codex")==book)return true;
   for(int i=0;i<p.m_150109_().m_6643_();i++)if(p.m_150109_().m_8020_(i)==book)return true;
   return false;
  }
  @Override public boolean m_6366_(Player p,int id){
   if(!Rules.enabled("codex")||!m_6875_(p)||book.m_41619_())return false;
   if(id==0)group(p,book);
   else if(id>0&&id<=8){
    int slot=data.m_6413_(id-1)-1;
    if(slot<0||TotemFinder.findBag(p)!=book||p.m_6117_())return false;
    FocusReservation.toggle(p,FocusReservation.Source.BAG,slot);
   }else return false;
   refresh();return true;
  }
  @Override public void m_150399_(int index,int button,ClickType mode,Player p){
   if(!m_6875_(p))return;
   if(mode==ClickType.SWAP){
    if(Rules.enabled("codex")&&index>=0&&index<48&&button>=0&&button<8&&!book.m_41619_()){
     var t=book.m_41784_();t.m_128379_("WheelAll",false);String key=ref(t,button);
     if(handler.getStackInSlot(index).m_41619_()||t.m_128451_(key)==index+1)t.m_128473_(key);
     else t.m_128405_(key,index+1);
     refresh();
    }
    return;
   }
   if(index>=0&&index<84&&m_38853_(index).m_7993_().m_41720_() instanceof Codex)return;
   super.m_150399_(index,button,mode,p);
  }
  @Override public ItemStack m_7648_(Player p,int i){
   if((!Rules.enabled("codex")&&i>=48)||i<0||i>=84)return ItemStack.f_41583_;
   var slot=m_38853_(i);var stack=slot.m_7993_();
   if(stack.m_41619_()||!slot.m_8010_(p)||stack.m_41720_() instanceof Codex)return ItemStack.f_41583_;
   var copy=stack.m_41777_();
   if(!m_38903_(stack,i<48?48:0,i<48?84:48,false))return ItemStack.f_41583_;
   if(stack.m_41619_())slot.m_5852_(ItemStack.f_41583_);else slot.m_6654_();
   slot.m_142406_(p,stack);return copy;
  }
 }
}

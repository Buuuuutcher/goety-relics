// Run with Java 17 and the built mod, Forge and NightConfig on the class path.
// Always use an isolated directory, including when run from a game instance.
import net.minecraftforge.common.ForgeConfigSpec;
import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import java.nio.file.*;
class ForgeConfigProbe {
 public static void main(String[] a)throws Exception{
  var f=Class.forName("goetyrelics.Rules").getDeclaredField("SPEC");
  f.setAccessible(true);
  var spec=(ForgeConfigSpec)f.get(null);
  Path p=Files.createTempDirectory("relic-probe").resolve("goetyrelics-common.toml");
  p.getParent().toFile().deleteOnExit();
  p.toFile().deleteOnExit();
  for(int i=0;i<4;i++){
   try(var cfg=CommentedFileConfig.builder(p).sync().build()){
    cfg.load();
    int changes=spec.correct(cfg);
    if(!spec.isCorrect(cfg))throw new AssertionError();
    System.out.println(i+" corrections "+changes+" "+cfg.get("balance.bonusDamage")+" "+cfg.get("relics.mandate"));
    if(i==0){
     cfg.save();
     if(!Files.readString(p).contains("冥府敕令"))throw new AssertionError();
     cfg.set("balance.bonusDamage",1.75);
     cfg.set("relics.mandate",false);
     cfg.set("targets.players",false);
    }else if(!Double.valueOf(1.75).equals(cfg.get("balance.bonusDamage"))||cfg.getOrElse("relics.mandate",true)||cfg.getOrElse("targets.players",true)||!cfg.getOrElse("feedback.sounds",false)||changes!=(i==2?1:0))throw new AssertionError();
    if(i==1)cfg.remove("feedback.sounds");
    cfg.save();
   }
  }
 }
}
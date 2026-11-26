package dk.ilii.compat;
import appeng.api.upgrades.*;
import appeng.core.definitions.AEItems;
import com.mojang.logging.LogUtils;
import jp.main.taikun.insaneae.upgrade.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.*;
import net.minecraft.world.Container;
public final class AccelerationCompat {
 private AccelerationCompat() {}
 public static void register() {
  int machines=0,added=0;
  for(Item machine:BuiltInRegistries.ITEM) {
   if(Upgrades.getMaxInstallable(AEItems.SPEED_CARD,machine)<=0)continue;
   machines++;
   for(InsaneSpeedCardType type:InsaneSpeedCardType.values()) {
    if(Upgrades.getMaxInstallable(type.item(),machine)>0)continue;
    Upgrades.add(type.item(),machine,1);added++;
   }
  }
  LogUtils.getLogger().info("[ILII ACCELERATION] Registered four card tiers across {} normal acceleration targets; {} missing associations added.",machines,added);
 }
 public static boolean isInsane(ItemStack stack){return stack.getItem() instanceof InsaneSpeedCardItem;}
 public static int multiplier(Object host){return host instanceof IUpgradeableObject o ? SpeedBoost.multiplier(o.getUpgrades()):1;}
 public static int scale(int value,Object host){return SpeedBoost.saturatingMultiply(value,multiplier(host));}
 public static int shorten(int ticks,int multiplier){return multiplier<=1?ticks:Math.max(1,(int)Math.ceil((double)ticks/multiplier));}
 public static int containerMultiplier(Container c){
  int result=1;
  for(InsaneSpeedCardType type:InsaneSpeedCardType.values()) {
   for(int i=36;i<40;i++)if(c.getItem(i).is(type.item())) {result=SpeedBoost.saturatingMultiply(result,type.multiplier());break;}
  }
  return result;
 }
 // Handheld integrations use a boolean/count API, not a machine speed. Keep its
 // documented count bounds so switches, item stacks and shot loops remain valid.
 public static int handheldCount(IUpgradeInventory inventory,int normal){
  if(!(inventory.getUpgradableItem().asItem() instanceof IUpgradeableItem))return normal;
  int count=normal;
  for(InsaneSpeedCardType type:InsaneSpeedCardType.values())count+=inventory.getInstalledUpgrades(type.item());
  return Math.min(inventory.getMaxInstalled(AEItems.SPEED_CARD),count);
 }
}

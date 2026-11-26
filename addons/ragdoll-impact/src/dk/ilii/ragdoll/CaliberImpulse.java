package dk.ilii.ragdoll;

import com.google.gson.JsonParser;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.entity.EntityKineticBullet;
import net.minecraft.resources.ResourceLocation;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/** Bounded game-feel impulse per cartridge; never uses health or gun damage. */
public final class CaliberImpulse {
 private static final Map<String,Double> FACTORS=load();
 private CaliberImpulse(){}
 private static Map<String,Double> load(){
  Map<String,Double> result=new HashMap<>();
  try(var stream=CaliberImpulse.class.getResourceAsStream("/ilii_caliber_impulses.json")){
   if(stream==null)throw new IllegalStateException("Missing caliber profiles");
   var json=JsonParser.parseReader(new InputStreamReader(stream,StandardCharsets.UTF_8)).getAsJsonObject();
   for(var entry:json.entrySet()){
    double value=entry.getValue().getAsDouble();
    if(!Double.isFinite(value)||value<.25||value>5)throw new IllegalStateException("Invalid caliber: "+entry.getKey());
    result.put(entry.getKey(),value);
   }
  }catch(java.io.IOException e){throw new IllegalStateException("Cannot load caliber profiles",e);}
  return Map.copyOf(result);
 }
 public static ResourceLocation ammo(EntityKineticBullet bullet,ResourceLocation gun){
  // The actual projectile wins, including guns that replace their cartridge.
  if(bullet!=null&&bullet.getAmmoId()!=null)return bullet.getAmmoId();
  if(gun==null)return null;
  return TimelessAPI.getCommonGunIndex(gun).map(i->i.getGunData().getAmmoId()).orElse(null);
 }
 public static double factor(ResourceLocation ammo){
  // New/unknown ammunition gets a conservative fixed impulse, not arbitrary damage scaling.
  return ammo==null?1.35:FACTORS.getOrDefault(ammo.toString(),1.35);
 }
}

package dk.reforged.arsenal;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.registries.*;
import java.util.*;

@Mod(Arsenal.ID)
public final class Arsenal {
    public static final String ID="reforged_arsenal";
    public static final List<String> NAMES=List.of("heavy_missile","bunker_missile","cluster_missile","siege_missile","airburst_missile","incendiary_missile","odin_rod","hydrogen_bomb");
    public static final DeferredRegister.Items ITEMS=DeferredRegister.createItems(ID);
    public static final DeferredRegister<EntityType<?>> ENTITIES=DeferredRegister.create(Registries.ENTITY_TYPE,ID);
    public static final DeferredRegister<CreativeModeTab> TABS=DeferredRegister.create(Registries.CREATIVE_MODE_TAB,ID);
    public static final List<DeferredItem<Item>> AMMO=new ArrayList<>();
    public static final List<DeferredHolder<EntityType<?>,EntityType<MissileEntity>>> MISSILES=new ArrayList<>();
    public static final DeferredHolder<EntityType<?>,EntityType<MissileEntity>> CHARGE;
    public static final DeferredHolder<EntityType<?>,EntityType<SatelliteEntity>> SATELLITE=ENTITIES.register("odin_satellite",()->EntityType.Builder.<SatelliteEntity>of(SatelliteEntity::new,MobCategory.MISC).sized(12,3).clientTrackingRange(32).updateInterval(1).fireImmune().build(ID+":odin_satellite"));
    static {
        for(int i=0;i<NAMES.size();i++){
            final int variant=i;final String name=NAMES.get(i);
            AMMO.add(ITEMS.registerSimpleItem(name,new Item.Properties().stacksTo(16)));
            MISSILES.add(ENTITIES.register(name,()->EntityType.Builder.<MissileEntity>of((type,level)->variant==6?new OdinEntity(type,level):new MissileEntity(type,level,variant,false),MobCategory.MISC)
                .sized(0.8f,0.8f).clientTrackingRange(24).updateInterval(1).fireImmune().build(ID+":"+name)));
        }
        CHARGE=ENTITIES.register("cluster_charge",()->EntityType.Builder.<MissileEntity>of((type,level)->new MissileEntity(type,level,2,true),MobCategory.MISC)
            .sized(0.25f,0.25f).clientTrackingRange(24).updateInterval(1).fireImmune().build(ID+":cluster_charge"));
        TABS.register("main",()->CreativeModeTab.builder().title(Component.translatable("itemGroup.reforged_arsenal"))
            .icon(()->AMMO.get(0).get().getDefaultInstance()).displayItems((params,out)->AMMO.forEach(out::accept)).build());
    }
    public Arsenal(IEventBus bus,ModContainer container){
        ITEMS.register(bus);ENTITIES.register(bus);TABS.register(bus);bus.addListener(ArsenalNetwork::register);
        container.registerConfig(ModConfig.Type.SERVER,ArsenalConfig.SERVER_SPEC,"reforged-arsenal-server.toml");
        container.registerConfig(ModConfig.Type.CLIENT,ArsenalConfig.CLIENT_SPEC,"reforged-arsenal-client.toml");
    }
    public static ResourceLocation id(String path){return ResourceLocation.fromNamespaceAndPath(ID,path);}
}

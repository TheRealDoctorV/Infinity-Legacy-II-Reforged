package reforged.blueprints.mixin;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEItemKey;
import igentuman.mbtool.util.*;
import igentuman.mbtool.item.MultibuilderItem;
import igentuman.mbtool.registration.MbtoolDataComponents;
import it.zerono.mods.extremereactors.gamecontent.multiblock.reactor.part.ReactorSolidAccessPortEntity;
import it.zerono.mods.zerocore.lib.data.IoDirection;
import mekanism.generators.common.tile.turbine.TileEntityTurbineRotor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(value=MultiblockBuilder.class,remap=false)
abstract class BuildMixin {
    @Shadow private static BlockPos rotateBlockPos(BlockPos pos,MultiblockStructure shape,int rotation){throw new AssertionError();}
    @Unique private static boolean reforged$turbine(MultiblockStructure shape){
        return "mbtool.structure.mekanism_turbine".equals(shape.getName()) || "mbtool.structure.reforged_industrial_turbine_mekanism".equals(shape.getName());
    }
    @Unique private static Item reforged$blade(){return BuiltInRegistries.ITEM.get(ResourceLocation.parse("mekanismgenerators:turbine_blade"));}
    @Unique private static int reforged$take(Player player,ItemStack tool,int requested,boolean simulate){
        if(requested<=0 || player.isCreative())return requested;
        int left=requested; Item blade=reforged$blade();
        var handler=((MultibuilderItem)tool.getItem()).getInventory(tool,player.level().registryAccess());
        for(int i=0;i<handler.getSlots()&&left>0;i++)if(handler.getStackInSlot(i).is(blade))left-=handler.extractItem(i,left,simulate).getCount();
        for(var stack:player.getInventory().items)if(left>0 && stack.is(blade)){
            int count=Math.min(left,stack.getCount());if(!simulate)stack.shrink(count);left-=count;
        }
        if(left>0 && player instanceof ServerPlayer sp && tool.getOrDefault(MbtoolDataComponents.ME_ACCESS.get(),false)){
            var grid=GridAccess.reforged$grid(sp);
            if(grid!=null)left-=(int)grid.getStorageService().getInventory().extract(AEItemKey.of(blade),left,simulate?Actionable.SIMULATE:Actionable.MODULATE,IActionSource.ofPlayer(sp));
        }
        return requested-left;
    }
    @Inject(method="buildMultiblock",at=@At("HEAD"),cancellable=true)
    private static void reforged$check(Level w,Player player,ItemStack tool,MultiblockStructure s,BlockPos origin,int rotation,CallbackInfoReturnable<MultiblockBuilder.BuildResult> ci){
        if(!reforged$turbine(s)||player.isCreative())return;
        int count=0;
        for(var e:s.getBlocks().entrySet())if(BuiltInRegistries.BLOCK.getKey(e.getValue().getBlock()).getPath().equals("turbine_rotor")){
            var pos=origin.offset(rotateBlockPos(e.getKey(),s,rotation));
            count+=w.getBlockEntity(pos) instanceof TileEntityTurbineRotor rotor?2-rotor.blades:2;
        }
        int available=reforged$take(player,tool,count,true);
        if(available<count)ci.setReturnValue(new MultiblockBuilder.BuildResult(false,Component.translatable("reforged_blueprints.blades",count-available)));
    }
    @Inject(method="buildMultiblock",at=@At("RETURN"))
    private static void reforged$finish(Level w,Player player,ItemStack tool,MultiblockStructure s,BlockPos origin,int rotation,CallbackInfoReturnable<MultiblockBuilder.BuildResult> ci){
        if(!ci.getReturnValue().isSuccess())return;
        String name=s.getName();
        if("mbtool.structure.reinforced_extreme_reactor".equals(name) || (name!=null && name.startsWith("mbtool.structure.zz_reforged_") && (name.endsWith("_max_power")||name.endsWith("_max_cyanite")))){
            var out=w.getBlockEntity(origin.offset(rotateBlockPos(new BlockPos(2,2,0),s,rotation)));
            if(out instanceof ReactorSolidAccessPortEntity port)port.setIoDirection(IoDirection.Output);
        }
        if(name!=null && (name.contains("mekanism") || name.contains("evaporation") || name.contains("naquadah")) && w instanceof net.minecraft.server.level.ServerLevel level){
            for(var e:s.getBlocks().entrySet()){
                var pos=origin.offset(rotateBlockPos(e.getKey(),s,rotation));
                if(w.getBlockEntity(pos) instanceof mekanism.common.tile.prefab.TileEntityMultiblock<?>){
                    reforged.blueprints.FormationChecks.afterPlacement(level,pos,e.getValue().getBlock());
                    break;
                }
            }
        }
        if(!reforged$turbine(s))return;
        for(var e:s.getBlocks().entrySet())if(BuiltInRegistries.BLOCK.getKey(e.getValue().getBlock()).getPath().equals("turbine_rotor")){
            var pos=origin.offset(rotateBlockPos(e.getKey(),s,rotation));
            if(w.getBlockEntity(pos) instanceof TileEntityTurbineRotor rotor){
                while(rotor.blades<2 && reforged$take(player,tool,1,false)==1){
                    if(!rotor.addBlade(false)){
                        if(!player.isCreative())player.getInventory().placeItemBackInInventory(new ItemStack(reforged$blade()));
                        break;
                    }
                }
            }
        }
    }
}


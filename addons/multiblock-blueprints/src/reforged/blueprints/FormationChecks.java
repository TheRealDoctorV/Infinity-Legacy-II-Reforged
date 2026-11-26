package reforged.blueprints;
import java.util.*;
import mekanism.common.tile.prefab.TileEntityMultiblock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

public final class FormationChecks {
    private FormationChecks() {}
    private record Check(Block block,long start){}
    private static final Map<ServerLevel,Map<BlockPos,Check>> pending=new WeakHashMap<>();
    public static void afterPlacement(ServerLevel level,BlockPos pos,Block block){
        pending.computeIfAbsent(level,l->new HashMap<>()).put(pos.immutable(),new Check(block,level.getGameTime()));
    }
    public static void tick(LevelTickEvent.Post event){
        if(!(event.getLevel() instanceof ServerLevel level))return;
        var jobs=pending.get(level);if(jobs==null)return;
        jobs.entrySet().removeIf(entry->{
            var pos=entry.getKey();var check=entry.getValue();long age=level.getGameTime()-check.start();
            if(age>80)return true;
            if(age!=2 && age!=12 && age!=40 && age!=80)return false;
            if(!level.hasChunkAt(pos))return false;
            if(!level.getBlockState(pos).is(check.block()) || !(level.getBlockEntity(pos) instanceof TileEntityMultiblock<?> tile))return true;
            if(!tile.getMultiblock().isFormed()){
                tile.getStructure().doImmediateUpdate(tile,true);
                if(!tile.getMultiblock().isFormed())tile.getStructure().runUpdate(tile);
            }
            return tile.getMultiblock().isFormed();
        });
        if(jobs.isEmpty())pending.remove(level);
    }
}


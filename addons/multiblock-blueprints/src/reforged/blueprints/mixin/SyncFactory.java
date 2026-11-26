package reforged.blueprints.mixin;
import igentuman.mbtool.network.SyncSingleStructurePacket;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
@Mixin(value=SyncSingleStructurePacket.class,remap=false)
public interface SyncFactory {
    @Invoker("<init>")
    static SyncSingleStructurePacket reforged$create(ResourceLocation id,CompoundTag tag,String name,int index,int total,boolean last){throw new AssertionError();}
}


package reforged.blueprints;

import igentuman.mbtool.network.SyncSingleStructurePacket;
import net.minecraft.nbt.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import reforged.blueprints.mixin.SyncFactory;
import java.util.Set;

public record LargeBlueprint(SyncSingleStructurePacket packet) implements CustomPacketPayload {
    public static final Type<LargeBlueprint> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("reforged_blueprints","reactor"));
    private static final Set<String> LARGE=Set.of("zz_reforged_reinforced_max_power","zz_reforged_reinforced_max_cyanite");
    public static boolean large(String name){return name!=null && LARGE.contains(name.replace("mbtool.structure.",""));}
    public static boolean large(SyncSingleStructurePacket p){return large(p.name());}
    public Type<LargeBlueprint> type(){return TYPE;}
    static final StreamCodec<RegistryFriendlyByteBuf,LargeBlueprint> CODEC=StreamCodec.of((buf,msg)->{
        var p=msg.packet();var source=p.nbt();var palette=source.getList("palette",Tag.TAG_COMPOUND);var blocks=source.getList("blocks",Tag.TAG_COMPOUND);
        if(!large(p)||palette.isEmpty()||palette.size()>64||blocks.size()!=49152)throw new IllegalArgumentException("Unexpected max reactor geometry");
        byte[] grid=new byte[49152];
        for(int i=0;i<blocks.size();i++){
            var b=blocks.getCompound(i);var pos=b.getList("pos",Tag.TAG_INT);
            int x=pos.getInt(0),y=pos.getInt(1),z=pos.getInt(2),state=b.getInt("state");
            if(x<0||x>=32||y<0||y>=48||z<0||z>=32||state<0||state>=palette.size()||b.contains("nbt"))throw new IllegalArgumentException("Invalid reactor block");
            int index=(x*48+y)*32+z;
            if(grid[index]!=0)throw new IllegalArgumentException("Duplicate reactor block");
            grid[index]=(byte)(state+1);
        }
        var tag=new CompoundTag();
        for(String key:source.getAllKeys())if(!key.equals("blocks"))tag.put(key,source.get(key));
        tag.putByteArray("grid",grid);
        SyncSingleStructurePacket.STREAM_CODEC.encode(buf,copy(p,tag));
    },buf->{
        var p=SyncSingleStructurePacket.STREAM_CODEC.decode(buf);var tag=p.nbt();
        var size=tag.getList("size",Tag.TAG_INT);int palettes=tag.getList("palette",Tag.TAG_COMPOUND).size();
        var grid=tag.getByteArray("grid");
        if(!large(p)||size.size()!=3||size.getInt(0)!=32||size.getInt(1)!=48||size.getInt(2)!=32||palettes==0||palettes>64||grid.length!=49152)throw new IllegalArgumentException("Invalid reactor template");
        var blocks=new ListTag();
        for(int i=0;i<grid.length;i++){
            int state=Byte.toUnsignedInt(grid[i])-1;
            if(state<0||state>=palettes)throw new IllegalArgumentException("Invalid reactor palette index");
            var pos=new ListTag();pos.add(IntTag.valueOf(i/(32*48)));pos.add(IntTag.valueOf((i/32)%48));pos.add(IntTag.valueOf(i%32));
            var b=new CompoundTag();b.put("pos",pos);b.putInt("state",state);blocks.add(b);
        }
        tag.remove("grid");tag.put("blocks",blocks);return new LargeBlueprint(p);
    });
    private static SyncSingleStructurePacket copy(SyncSingleStructurePacket p,CompoundTag tag){
        return SyncFactory.reforged$create(p.id(),tag,p.name(),p.index(),p.total(),p.isLast());
    }
}


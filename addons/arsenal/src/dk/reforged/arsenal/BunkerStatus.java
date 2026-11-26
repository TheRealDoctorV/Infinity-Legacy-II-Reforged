package dk.reforged.arsenal;

import java.util.UUID;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Owner-only server telemetry. Depth is vertical displacement after solid contact. */
public record BunkerStatus(UUID missile,int phase,double depth,int selectedDepth) implements CustomPacketPayload {
    public static final int PENETRATING=0,DETONATED=1,LIMIT=2;
    public static final Type<BunkerStatus> TYPE=new Type<>(Arsenal.id("bunker_status"));
    public static final StreamCodec<RegistryFriendlyByteBuf,BunkerStatus> CODEC=new StreamCodec<>(){
        public BunkerStatus decode(RegistryFriendlyByteBuf b){return new BunkerStatus(b.readUUID(),b.readVarInt(),b.readDouble(),b.readVarInt());}
        public void encode(RegistryFriendlyByteBuf b,BunkerStatus s){b.writeUUID(s.missile);b.writeVarInt(s.phase);b.writeDouble(s.depth);b.writeVarInt(s.selectedDepth);}
    };
    public Type<BunkerStatus> type(){return TYPE;}
    public static void receive(BunkerStatus s){dk.reforged.arsenal.client.BunkerHud.receive(s);}
}

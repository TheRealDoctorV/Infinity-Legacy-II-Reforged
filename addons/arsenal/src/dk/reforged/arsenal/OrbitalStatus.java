package dk.reforged.arsenal;
import java.util.UUID;
import java.util.Optional;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
/** Server-confirmed presentation; no client authority over impacts or mission phase. */
public record OrbitalStatus(UUID mission,int phase,int ticksLeft,int totalLeft,Vec3 target,Optional<UUID> satellite,Vec3 satellitePosition) implements CustomPacketPayload {
    /** Compatibility for old test fixtures only; live producers must supply authoritative positions. */
    public OrbitalStatus(UUID mission,int phase,int ticksLeft,int totalLeft){this(mission,phase,ticksLeft,totalLeft,Vec3.ZERO,Optional.empty(),Vec3.ZERO);}
    public static final Type<OrbitalStatus> TYPE=new Type<>(Arsenal.id("orbital_status"));
    public static final StreamCodec<RegistryFriendlyByteBuf,OrbitalStatus> CODEC=new StreamCodec<>(){
        public OrbitalStatus decode(RegistryFriendlyByteBuf b){
            return new OrbitalStatus(b.readUUID(),b.readVarInt(),b.readVarInt(),b.readVarInt(),
                readPosition(b),b.readBoolean()?Optional.of(b.readUUID()):Optional.empty(),readPosition(b));
        }
        public void encode(RegistryFriendlyByteBuf b,OrbitalStatus p){
            b.writeUUID(p.mission);b.writeVarInt(p.phase);b.writeVarInt(p.ticksLeft);b.writeVarInt(p.totalLeft);
            writePosition(b,p.target);b.writeBoolean(p.satellite.isPresent());p.satellite.ifPresent(b::writeUUID);writePosition(b,p.satellitePosition);
        }
    };
    private static Vec3 readPosition(RegistryFriendlyByteBuf b){return new Vec3(b.readDouble(),b.readDouble(),b.readDouble());}
    private static void writePosition(RegistryFriendlyByteBuf b,Vec3 v){b.writeDouble(v.x);b.writeDouble(v.y);b.writeDouble(v.z);}
    public Type<OrbitalStatus> type(){return TYPE;}
    public static void receive(OrbitalStatus status){dk.reforged.arsenal.client.OrbitalClient.receive(status);}
}

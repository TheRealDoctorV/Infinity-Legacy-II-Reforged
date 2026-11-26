package dk.reforged.arsenal;

import java.util.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ua.zentix.incoming.entity.StrikeProjectile;
import ua.zentix.incoming.net.S2C;

/** Clientbound, bounded visual metadata accompanying Incoming's unchanged FarFlights packet. */
public record TacticalFlightMarks(List<UUID> ids) implements CustomPacketPayload {
    public TacticalFlightMarks {
        ids=List.copyOf(ids);
        if(ids.size()>64) throw new IllegalArgumentException("Too many tactical flight identities");
    }
    public static final Type<TacticalFlightMarks> TYPE = new Type<>(Arsenal.id("tactical_flight_marks"));
    public static final StreamCodec<RegistryFriendlyByteBuf,TacticalFlightMarks> CODEC = new StreamCodec<>() {
        public TacticalFlightMarks decode(RegistryFriendlyByteBuf b) {
            int n=b.readVarInt();
            if(n<0||n>64) throw new io.netty.handler.codec.DecoderException("Invalid tactical identity count");
            var ids=new ArrayList<UUID>(n);
            for(int i=0;i<n;i++)ids.add(b.readUUID());
            return new TacticalFlightMarks(ids);
        }
        public void encode(RegistryFriendlyByteBuf b,TacticalFlightMarks p) {
            b.writeVarInt(p.ids.size());
            p.ids.forEach(b::writeUUID);
        }
    };
    @Override public Type<TacticalFlightMarks> type(){return TYPE;}

    public static TacticalFlightMarks forFlights(List<StrikeProjectile> flights,S2C.FarFlights sent) {
        var tactical=new HashSet<UUID>();
        for(var flight:flights)if(flight instanceof TacticalIcbmEntity)tactical.add(flight.getUUID());
        return new TacticalFlightMarks(sent.flights().stream().map(S2C.FarFlight::id).filter(tactical::contains).distinct().toList());
    }
}

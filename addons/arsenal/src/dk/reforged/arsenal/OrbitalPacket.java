package dk.reforged.arsenal;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ua.zentix.incoming.net.C2S;
public record OrbitalPacket(C2S.Fire order,OrbitalOptions options) implements CustomPacketPayload {
    public static final Type<OrbitalPacket> TYPE=new Type<>(Arsenal.id("orbital_order"));
    public static final StreamCodec<RegistryFriendlyByteBuf,OrbitalPacket> CODEC=new StreamCodec<>(){
        public OrbitalPacket decode(RegistryFriendlyByteBuf b){return new OrbitalPacket(C2S.Fire.CODEC.decode(b),OrbitalOptions.read(b));}
        public void encode(RegistryFriendlyByteBuf b,OrbitalPacket p){C2S.Fire.CODEC.encode(b,p.order());p.options.write(b);}
    };
    public Type<OrbitalPacket> type(){return TYPE;}
}

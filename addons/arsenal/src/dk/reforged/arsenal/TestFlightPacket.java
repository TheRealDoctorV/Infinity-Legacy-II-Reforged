package dk.reforged.arsenal;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ua.zentix.incoming.net.C2S;
public record TestFlightPacket(C2S.Fire order,FlightOptions options) implements CustomPacketPayload {
    public static final Type<TestFlightPacket> TYPE=new Type<>(Arsenal.id("test_flight"));
    public static final StreamCodec<RegistryFriendlyByteBuf,TestFlightPacket> CODEC=new StreamCodec<>(){
        public TestFlightPacket decode(RegistryFriendlyByteBuf b){return new TestFlightPacket(C2S.Fire.CODEC.decode(b),FlightOptions.read(b));}
        public void encode(RegistryFriendlyByteBuf b,TestFlightPacket p){C2S.Fire.CODEC.encode(b,p.order());p.options().write(b);}
    };
    public Type<TestFlightPacket> type(){return TYPE;}
    public record Cancel() implements CustomPacketPayload {
        public static final Type<Cancel> TYPE=new Type<>(Arsenal.id("cancel_test"));
        public Type<Cancel> type(){return TYPE;}
    }
}

package dk.reforged.arsenal;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class ArsenalNetwork {
    // Required versioned channel prevents using extended Incoming IDs against a
    // server without this addon, or with a different set of enum IDs.
    public static void register(RegisterPayloadHandlersEvent event){
        var registrar=event.registrar("0.5.5");
        registrar.playBidirectional(Protocol.TYPE,StreamCodec.unit(new Protocol()),(payload,context)->{});
        registrar.playToServer(OrbitalPacket.TYPE,OrbitalPacket.CODEC,OrbitalOrders::receive);
        registrar.playToClient(BunkerStatus.TYPE,BunkerStatus.CODEC,(payload,context)->BunkerStatus.receive(payload));
        registrar.playToClient(OrbitalStatus.TYPE,OrbitalStatus.CODEC,(payload,context)->OrbitalStatus.receive(payload));
        registrar.playToServer(TestFlightPacket.TYPE,TestFlightPacket.CODEC,TestFlightServer::receive);
        registrar.playToServer(TestFlightPacket.Cancel.TYPE,StreamCodec.unit(new TestFlightPacket.Cancel()),(payload,context)->TestFlightServer.cancel(context.player().getUUID()));
    }
    public record Protocol() implements CustomPacketPayload {
        public static final Type<Protocol> TYPE=new Type<>(Arsenal.id("protocol"));
        @Override public Type<Protocol> type(){return TYPE;}
    }
}

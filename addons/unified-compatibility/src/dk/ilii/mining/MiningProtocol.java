package dk.ilii.mining;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record MiningProtocol() implements CustomPacketPayload {
    public static final Type<MiningProtocol> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("ilii_mining","mineral_schema"));
    public static final StreamCodec<RegistryFriendlyByteBuf,MiningProtocol> CODEC=StreamCodec.unit(new MiningProtocol());
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}

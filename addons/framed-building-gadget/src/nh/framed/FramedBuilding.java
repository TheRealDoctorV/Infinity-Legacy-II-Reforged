package nh.framed;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import com.direwolf20.buildinggadgets2.common.items.BaseGadget;
import com.direwolf20.buildinggadgets2.common.items.GadgetBuilding;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.*;
import xfacthd.framedblocks.api.blueprint.BlueprintData;
import xfacthd.framedblocks.api.camo.CamoContainerHelper;
import xfacthd.framedblocks.api.block.blockentity.FramedBlockEntity;

@Mod(FramedBuilding.ID)
public class FramedBuilding {
    public static final String ID = "framedbuilding";
    private static final DeferredRegister<DataComponentType<?>> TYPES = DeferredRegister.create(net.minecraft.core.registries.Registries.DATA_COMPONENT_TYPE, ID);
    static final DeferredHolder<DataComponentType<?>,DataComponentType<Boolean>> ENABLED = TYPES.register("enabled",
        () -> DataComponentType.<Boolean>builder().persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL).build());
    static final DeferredHolder<DataComponentType<?>,DataComponentType<BlueprintData>> SAMPLE = TYPES.register("sample",
        () -> DataComponentType.<BlueprintData>builder().persistent(BlueprintData.CODEC).networkSynchronized(BlueprintData.STREAM_CODEC).build());

    public FramedBuilding(IEventBus bus) {
        TYPES.register(bus);
        bus.addListener(FramedBuilding::registerPayload);
    }
    public static boolean enabled(ItemStack gadget) {
        return gadget.getItem() instanceof GadgetBuilding && gadget.getOrDefault(ENABLED, false);
    }
    public static BlueprintData sample(ItemStack gadget) {
        return enabled(gadget) ? gadget.get(SAMPLE) : null;
    }
    public static void select(ItemStack gadget, FramedBlockEntity frame) {
        var original = frame == null ? null : frame.writeToBlueprint();
        if (original == null || original.camos().isEmptyOrContentsEmpty()) {
            gadget.remove(SAMPLE);
        } else {
            gadget.set(SAMPLE, new BlueprintData(original.block(), original.camos(), false, false, false, net.minecraft.world.item.component.BlockItemStateProperties.EMPTY, Optional.empty()));
        }
    }
    // Both the initial energy check and the tick that actually builds must price the same materials.
    public static List<ItemStack> cost(List<ItemStack> frames, ItemStack gadget, BlockState state) {
        var sample = sample(gadget);
        if (sample == null || !state.is(sample.block()) || frames.isEmpty()) return frames;
        var required = new ArrayList<>(frames);
        for (var camo : sample.camos()) {
            if (camo.isEmpty()) continue;
            // The BG2 item extractor cannot account for fluids or component-specific materials.
            if (!camo.getFactory().canTriviallyConvertToItemStack()) return List.of();
            var material = CamoContainerHelper.dropCamo(camo);
            if (material.isEmpty() || !material.getComponentsPatch().isEmpty()) return List.of();
            required.add(material);
        }
        return required;
    }

    public record Setting(boolean enabled) implements CustomPacketPayload {
        static final Type<Setting> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ID, "setting"));
        static final StreamCodec<FriendlyByteBuf,Setting> CODEC =
            StreamCodec.composite(ByteBufCodecs.BOOL, Setting::enabled, Setting::new);
        public Type<Setting> type() { return TYPE; }
    }
    private static void registerPayload(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(Setting.TYPE, Setting.CODEC, (packet, context) -> {
            var held = BaseGadget.getGadget(context.player());
            if (held.getItem() instanceof GadgetBuilding) held.set(ENABLED, packet.enabled());
        });
    }
}

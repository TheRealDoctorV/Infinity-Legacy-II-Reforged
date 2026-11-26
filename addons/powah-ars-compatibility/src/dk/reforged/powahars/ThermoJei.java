package dk.reforged.powahars;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import owmii.powah.block.thermo.ThermoBlock;
import owmii.powah.compat.jei.JeiHeatSourceCategory;

@JeiPlugin
public final class ThermoJei implements IModPlugin {
    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(PackFix.ID, "thermo_generators");
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        for (var entry : BuiltInRegistries.BLOCK.entrySet()) {
            if (entry.getKey().location().getNamespace().equals("powahbeyondnitro")
                    && entry.getValue() instanceof ThermoBlock generator) {
                registration.addRecipeCatalyst(generator, JeiHeatSourceCategory.TYPE);
            }
        }
    }
}

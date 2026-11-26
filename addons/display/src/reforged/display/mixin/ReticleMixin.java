package reforged.display.mixin;

import com.google.gson.*;
import com.tacz.guns.resource.manager.LazyJsonDataManager;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.Set;

@Mixin(value=LazyJsonDataManager.class,remap=false)
abstract class ReticleMixin {
    @Inject(method="loadResourceFromElement",at=@At("HEAD"))
    private void stabilize(ResourceLocation id, JsonElement element, CallbackInfoReturnable<?> ci) {
        String path = id.getPath();
        if (!path.startsWith("attachment/") || !element.isJsonObject()) return;
        String model = path.substring("attachment/".length());
        Set<String> groups = switch (id.getNamespace()) {
            case "asos" -> switch(model) {
                case "sight_smtbd_cm2hp_10t60x56_geo" -> Set.of("scope_division_reticle_r","scope_division_reticle_l","scope_division_reticle_t","scope_division_reticle_b","scope_division_illuminated");
                case "sight_vortex_razorhdg3_1t10x24_geo","sight_vortex_razorhdg3_6t36x56_geo" -> Set.of("scope_division_reticle_horz","scope_division_reticle_vert","scope_division_illuminated");
                case "sight_deon_d80hv56wtixgr_geo","sight_eotech_vudu_ffp_5t25x50_geo","sight_te_mrpro3x30ir_geo" -> Set.of("division_reticle","division_illuminated");
                case "sight_hilux_m20vts_geo" -> Set.of("division_2");
                default -> Set.of();
            };
            case "expanded_arsenal" -> switch(model) {
                case "nxs_geo" -> Set.of("bone","dot_illuminated");
                case "pso1_geo" -> Set.of("sight_picture");
                case "m82_geo","pu_geo","scope_psg_geo" -> Set.of("division","division2");
                default -> Set.of();
            };
            default -> Set.of();
        };
        boolean nxs=id.getNamespace().equals("expanded_arsenal") && model.equals("nxs_geo");
        if (groups.isEmpty()) return;
        // Dense graduations merge when tiny tick marks get enlarged in both dimensions.
        boolean compactReticle = switch (id.getNamespace()) {
            case "asos" -> model.equals("sight_smtbd_cm2hp_10t60x56_geo") || model.equals("sight_deon_d80hv56wtixgr_geo");
            case "expanded_arsenal" -> model.equals("pso1_geo");
            default -> false;
        };
        float thickness = nxs ? .00105f : compactReticle ? .00165f : .0032f;
        JsonArray geometries = element.getAsJsonObject().getAsJsonArray("minecraft:geometry");
        if (geometries == null) return;
        for (JsonElement geometry : geometries) {
            for (JsonElement part : geometry.getAsJsonObject().getAsJsonArray("bones")) {
                JsonObject bone = part.getAsJsonObject();
                if (nxs && "ammo_count_text".equals(bone.get("name").getAsString())) {
                    // Centre the complete readout within the lower right quadrant of the lens.
                    bone.getAsJsonArray("pivot").set(0,new JsonPrimitive(-0.47f));
                }
                if (!groups.contains(bone.get("name").getAsString()) || !bone.has("cubes")) continue;
                for (JsonElement primitive : bone.getAsJsonArray("cubes")) {
                    JsonObject cube = primitive.getAsJsonObject();
                    JsonArray origin = cube.getAsJsonArray("origin"), size = cube.getAsJsonArray("size");
                    float depth = Math.abs(origin.get(2).getAsFloat());
                    if (depth < 45) continue;
                    float minimum = depth * thickness;
                    float markLength = Math.max(size.get(0).getAsFloat(), size.get(1).getAsFloat());
                    if (compactReticle && markLength > 0) minimum = Math.min(minimum, Math.max(depth * .00105f, markLength));
                    for (int axis=0; axis<2; axis++) {
                        float width = size.get(axis).getAsFloat();
                        if (width <= 0 || width >= minimum) continue;
                        // Preserve the length of the NXS graduation marks and the shape of its dot.
                        if (nxs && width >= size.get(1-axis).getAsFloat()) continue;
                        if (compactReticle && width == markLength && markLength >= depth * .00105f) continue;
                        origin.set(axis,new JsonPrimitive(origin.get(axis).getAsFloat() - (minimum-width)/2));
                        size.set(axis,new JsonPrimitive(minimum));
                    }
                }
            }
        }
    }
}





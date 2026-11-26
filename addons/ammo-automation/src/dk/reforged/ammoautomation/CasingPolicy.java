package dk.reforged.ammoautomation;

import java.util.Set;

/** Audited AmmoIds, not Minecraft item IDs (all ammunition uses tacz:ammo). */
public final class CasingPolicy {
    private CasingPolicy() { }

    public static final Set<String> NO_SPENT_CASING = Set.of(
        // Rockets and grenades; their original recipes are maintained separately, unchanged.
        "tacz:rpg_rocket", "tacz:40mm", "daffas_arsenal:daffas_40mm", "ccrp:195x55",
        // Cells, a disposable battery, water, caseless propellant and uncraftable special ammo.
        "tacz:thunder_cell", "daffas_arsenal:elektrikal", "daffas_arsenal:water",
        "ccrp:47x43caseless", "ccrp:127x55_entity_eraser",
        // Explicit grenade AmmoIds referenced by installed CCRP alternate-ammo metadata.
        "ts:40mm_m1060", "ts:40mm_m433", "ts:40mm_m576", "ts:40mm_m651", "ts:40mm_m680"
    );

    public static boolean hasSpentCasing(String ammoId) {
        return ammoId != null && !ammoId.isEmpty() && !NO_SPENT_CASING.contains(ammoId);
    }
}

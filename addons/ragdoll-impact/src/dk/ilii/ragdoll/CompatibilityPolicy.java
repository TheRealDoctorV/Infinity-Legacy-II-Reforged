package dk.ilii.ragdoll;

import java.util.Set;

/** Narrow list of visually confirmed failures; unknown mobs are not mass-disabled. */
public final class CompatibilityPolicy {
    private CompatibilityPolicy() {}
    public static final Set<String> NATIVE_DEATH = Set.of(
        "cataclysm:kobolediator", "cataclysm:maledictus",
        "ars_elemental:flashjack_entity", "simplyswords:caelestis_hollow",
        "simplyswords:caelestis_dreadglare", "simplyswords:caelestis_riftling",
        "thaumaturge:eldritch_golem", "thaumaturge:mind_spider");
}

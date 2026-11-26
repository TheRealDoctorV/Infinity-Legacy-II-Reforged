package dk.reforged.salvage;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.api.item.builder.AttachmentItemBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import java.util.ArrayList;
import java.util.List;

/** Roll a fitting set once when a new enemy receives its weapon. Never touches drops. */
public final class EnemyAttachments {
    private EnemyAttachments() {}
    private static List<String> ids(String text) { return List.of(text.split(" ")); }
    private static final List<String> DOTS = ids("tacz:sight_coyote tacz:sight_uh1 tacz:sight_t2 tacz:sight_552 tacz:sight_exp3 tacz:sight_apm4s tacz:sight_acro_rifle tacz:sight_fastfire_rifle daffas_arsenal:reflect_redot daffas_arsenal:scope_m2ampon");
    private static final List<String> RU_DOTS = ids("tacz:sight_okp7 tacz:sight_1p87 tacz:sight_pk06_rifle tacz:sight_t2");
    private static final List<String> PISTOL_DOTS = ids("tacz:sight_sro_dot tacz:sight_rmr_dot tacz:sight_deltapoint_pistol tacz:sight_fastfire_pistol tacz:sight_acro_pistol tacz:sight_pk06_pistol tacz:sight_t1");
    private static final List<String> COMBAT_SCOPES = ids("tacz:scope_lpvo_1_6 tacz:scope_elcan_4x tacz:scope_acog_ta31 tacz:scope_hamr tacz:scope_c79 tacz:scope_vudu daffas_arsenal:scope_g36 daffas_arsenal:scope_g362");
    private static final List<String> RU_SCOPES = ids("tacz:scope_pso_1 expanded_arsenal:pso1 tacz:scope_lpvo_1_6");
    private static final List<String> LONG_SCOPES = ids("tacz:scope_standard_8x tacz:scope_mk4ert tacz:scope_mk5hd tacz:scope_amg_10 tacz:scope_vudu tacz:scope_98k expanded_arsenal:scope_psg expanded_arsenal:pso1 expanded_arsenal:pu expanded_arsenal:nxs expanded_arsenal:m4 expanded_arsenal:m82 expanded_arsenal:no32 daffas_arsenal:scope_ssg69 daffas_arsenal:scope_wawan2000");
    private static final List<String> BRAKES = ids("tacz:muzzle_compensator_trident tacz:muzzle_brake_cyclone_d2 tacz:muzzle_brake_cthulhu tacz:muzzle_brake_pioneer tacz:muzzle_brake_trex xiaomantou:ax50_muzzle");
    private static final List<String> SUPPRESSORS = ids("tacz:muzzle_silencer_knight_qd tacz:muzzle_silencer_phantom_s1 tacz:muzzle_silencer_socom_rc1 tacz:muzzle_silencer_ursus tacz:muzzle_silencer_vulture tacz:muzzle_silencer_mirage tacz:muzzle_silencer_wraith expanded_arsenal:muzzle_silencer_kac expanded_arsenal:silencer_sr daffas_arsenal:muzzle_silencer_heknah daffas_arsenal:muzzle_silencer_bandage");
    private static final List<String> PISTOL_MUZZLES = ids("expanded_arsenal:muzzle_silencer_kac tacz:muzzle_silencer_phantom_s1 tacz:muzzle_silencer_ptilopsis atea:muzzle_osprey45");
    private static final List<String> SHOTGUN_MUZZLES = ids("tacz:muzzle_choke_sg tacz:muzzle_brake_mastiff_sg tacz:muzzle_silencer_sg expanded_arsenal:can");
    private static final List<String> GRIPS = ids("tacz:grip_vertical_military tacz:grip_vertical_ranger tacz:grip_vertical_talon tacz:grip_td tacz:grip_magpul_afg tacz:grip_magpul_afg_2 tacz:grip_se_5 tacz:grip_troy tacz:grip_cobra");
    private static final List<String> RU_GRIPS = ids("tacz:grip_rk0 tacz:grip_rk1_b25u tacz:grip_rk6 tacz:grip_osovets_black");
    private static final List<String> STOCKS = ids("tacz:stock_carbon_bone_c5 tacz:stock_heavy_ctr tacz:stock_militech_b5 tacz:stock_moe tacz:stock_m4ss tacz:stock_hk_slim_line tacz:stock_tactical_ar tacz:stock_ripstock tacz:stock_psg daffas_arsenal:makten_stock");
    private static final List<String> RU_STOCKS = ids("tacz:stock_ak12 tacz:stock_carbon_bone_c5 tacz:stock_heavy_ctr");
    private static final List<String> SHOTGUN_STOCKS = ids("tacz:stock_heavy_spas_12 tacz:stock_tactical_spas_12");
    private static final List<String> LASERS = ids("tacz:laser_peq15 tacz:laser_ngal tacz:laser_lopro tacz:laser_compact daffas_arsenal:laser_regular");

    public static void populate(HolderLookup.Provider registry, ItemStack weapon, IGun gun,
                                RandomSource random, boolean soldier) {
        var optional = TimelessAPI.getCommonGunIndex(gun.getGunId(weapon));
        if (optional.isEmpty()) return;
        String type = optional.get().getType();
        if (type.equals("rpg")) return;
        boolean pistol = type.equals("pistol"), shotgun = type.equals("shotgun");
        boolean precision = type.equals("sniper") || type.equals("dmr");
        String path = gun.getGunId(weapon).getPath();
        boolean russian = path.startsWith("ak") || path.startsWith("zenit_") || path.startsWith("rpk")
            || path.startsWith("as_val") || path.equals("asval") || path.startsWith("sr3")
            || path.startsWith("sr_3") || path.startsWith("pp19") || path.equals("vss")
            || path.equals("svd") || path.equals("dragunov") || path.equals("pkm") || path.equals("a545");
        int roll = random.nextInt(100);
        if (soldier && roll < 8 && !precision) return;
        int level = roll < (soldier ? 30 : 40) ? 0 : roll < (soldier ? 75 : 85) ? 1 : 2;
        List<String> dots = russian ? concat(RU_DOTS, DOTS) : DOTS;
        List<String> optics = pistol ? PISTOL_DOTS : precision
            ? (russian ? concat(RU_SCOPES, LONG_SCOPES) : LONG_SCOPES)
            : !shotgun && !type.equals("smg") && level > 0 && random.nextInt(100) < 35
                ? (russian ? RU_SCOPES : COMBAT_SCOPES) : dots;
        if (precision || random.nextInt(100) < (level == 0 ? 65 : 95))
            installOne(registry, weapon, gun, AttachmentType.SCOPE, optics, random);
        if (random.nextInt(100) < (level == 0 ? 20 : level == 1 ? 65 : 90)) {
            List<String> muzzles = pistol ? PISTOL_MUZZLES : shotgun ? SHOTGUN_MUZZLES
                : level == 2 ? SUPPRESSORS : concat(BRAKES, SUPPRESSORS);
            installOne(registry, weapon, gun, AttachmentType.MUZZLE, muzzles, random);
        }
        if (!pistol && random.nextInt(100) < (level == 0 ? 15 : 75)) {
            List<String> grips = precision || type.equals("mg") ? concat(ids("expanded_arsenal:harris"), GRIPS)
                : russian ? concat(RU_GRIPS, GRIPS) : GRIPS;
            installOne(registry, weapon, gun, AttachmentType.GRIP, grips, random);
        }
        if (!pistol && random.nextInt(100) < (level == 0 ? 15 : 65))
            installOne(registry, weapon, gun, AttachmentType.STOCK,
                shotgun ? concat(SHOTGUN_STOCKS, STOCKS) : russian ? concat(RU_STOCKS, STOCKS) : STOCKS, random);
        if (!pistol && level == 2 && random.nextInt(100) < 40)
            installOne(registry, weapon, gun, AttachmentType.LASER, LASERS, random);
    }

    private static List<String> concat(List<String> first, List<String> second) {
        var result = new ArrayList<>(first);
        for (String id : second) if (!result.contains(id)) result.add(id);
        return result;
    }

    private static void installOne(HolderLookup.Provider registry, ItemStack weapon, IGun gun,
                                    AttachmentType type, List<String> choices, RandomSource random) {
        if (!gun.allowAttachmentType(weapon, type)) return;
        var compatible = new ArrayList<ItemStack>();
        for (String id : choices) {
            var location = ResourceLocation.parse(id);
            if (TimelessAPI.getCommonAttachmentIndex(location).isEmpty()) continue;
            ItemStack attachment = AttachmentItemBuilder.create().setId(location).build();
            if (gun.allowAttachment(weapon, attachment)) compatible.add(attachment);
        }
        if (!compatible.isEmpty())
            gun.installAttachment(registry, weapon, compatible.get(random.nextInt(compatible.size())));
    }
}

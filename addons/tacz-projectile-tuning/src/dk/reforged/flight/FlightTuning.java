package dk.reforged.flight;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

public final class FlightTuning {
    private FlightTuning() {}

    // These are game ammunition IDs. Unknown ammunition keeps its pack's original flight.
    private static int bonus(String ammo) {
        return switch (ammo) {
            case "ea:22lr", "tacz:22wmr", "tacz:9mm", "ea:9x18", "ea:380auto",
                 "ea:32acp", "ea:30mauser", "tacz:763mauser", "tacz:762x25",
                 "tacz:45acp", "daffas_arsenal:acp45", "ccrp:40sw", "tacz:10mm",
                 "tacz:357mag", "ccrp:44mag", "ea:44magnum", "expanded_arsenal:38lc",
                 "expanded_arsenal:38special", "expanded_arsenal:44_40", "expanded_arsenal:455web",
                 "expanded_arsenal:762r", "expanded_arsenal:45colt", "expanded_arsenal:9x22mmr",
                 "tacz:50ae", "daffas_arsenal:500", "tacz:500mag" -> 7;
            case "ea:10g", "ea:20g", "tacz:12g", "tacz:410_bore", "classicr:357mag_snakeshot" -> 8;
            case "tacz:556x45", "tacz:545x39", "tacz:762x39", "tacz:762x39copper",
                 "tacz:58x42", "tacz:57x28", "tacz:46x30", "tacz:9x39", "ea:9x39",
                 "tacz:300blk", "ea:300blk", "ea:792x33", "expanded_arsenal:30c",
                 "expanded_arsenal:351wsl", "tacz:45_70", "ccrp:127x55", "ea:127x55",
                 "ccrp:47x43caseless", "ccrp:545x39_7n39", "ccrp:545x39_7n40",
                 "ccrp:545x39_bp", "ccrp:545x39_ps", "ccrp:556x45_m855", "ccrp:556x45_m855a1",
                 "ccrp:556x45_m995", "ccrp:556x45_sost", "ccrp:556x45_m855a2_f", "ccrp:58x42_dbx95", "ccrp:58x42_dpb191",
                 "ccrp:58x42_dvc12", "ccrp:58x42_dvx12", "apdf:0950x38", "apdf:1163x39",
                 "expanded_arsenal:700ne" -> 15;
            case "tacz:308", "tacz:30_06", "tacz:762x54", "tacz:792x57", "tacz:68x51fury",
                 "ccrp:68x51tvcm", "ccrp:762x51_m61", "ccrp:762x51_m80", "ccrp:762x51_m948_slap",
                 "ccrp:762x51_m993", "expanded_arsenal:303", "expanded_arsenal:65x55" -> 18;
            case "ccrp:300wm", "ccrp:65cm", "tacz:338", "ea:408cheytac", "tacz:416barrett",
                 "tacz:50bmg" -> 22;
            default -> 0;
        };
    }

    public static JsonElement adjust(JsonElement source) {
        if (!source.isJsonObject()) return source;
        JsonObject gun = source.getAsJsonObject();
        if (!gun.has("ammo") || !gun.get("ammo").isJsonPrimitive()
                || !gun.has("bullet") || !gun.get("bullet").isJsonObject()) return source;
        int percent = bonus(gun.get("ammo").getAsString());
        if (percent == 0) return source;
        JsonObject bullet = gun.getAsJsonObject("bullet");
        if (!bullet.has("speed") || !bullet.get("speed").isJsonPrimitive()
                || !bullet.getAsJsonPrimitive("speed").isNumber()) return source;
        if (bullet.has("explosion") && bullet.get("explosion").isJsonObject()) {
            JsonObject explosion = bullet.getAsJsonObject("explosion");
            if (explosion.has("explode") && explosion.get("explode").getAsBoolean()) return source;
        }
        double previous = bullet.get("speed").getAsDouble();
        if (!(previous > 0) || !Double.isFinite(previous)) return source;
        JsonObject result = gun.deepCopy();
        result.getAsJsonObject("bullet").addProperty("speed", previous * (100 + percent) / 100);
        return result;
    }
}

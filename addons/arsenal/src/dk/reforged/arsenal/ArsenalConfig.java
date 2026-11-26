package dk.reforged.arsenal;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Live world balance and local smoke preferences. No value requires a world restart. */
public final class ArsenalConfig {
    public static final ModConfigSpec SERVER_SPEC, CLIENT_SPEC;
    public static final ModConfigSpec.IntValue CRUISE_ALTITUDE, TOP_ATTACK_ALTITUDE, SMOKE_SECONDS, NUCLEAR_SMOKE_SECONDS, LAUNCH_SMOKE_SECONDS;
    public static final ModConfigSpec.BooleanValue AUTO_ODIN_CAMERA;
    static {
        var server=new ModConfigSpec.Builder();
        server.translation("reforged_arsenal.config.flight").push("flight");
        CRUISE_ALTITUDE=server.comment("Minimum absolute cruise Y for Incoming and Reforged cruise missiles. Terrain can raise it; dimension/roof limits can lower it. Low approach remains low. Captured at launch, so edits apply to the next missile without restarting.")
            .translation("reforged_arsenal.config.cruise_altitude")
            .defineInRange("cruise_altitude",200,-2032,2032);
        TOP_ATTACK_ALTITUDE=server.comment("Top attack cruise altitude (absolute Y). Also stays at least 90 blocks above the target; limited by world height. Captured at launch.")
            .translation("reforged_arsenal.config.top_attack_altitude")
            .defineInRange("top_attack_altitude",224,64,512);
        server.pop(); SERVER_SPEC=server.build();
        var client=new ModConfigSpec.Builder();
        client.translation("reforged_arsenal.config.smoke").push("smoke");
        SMOKE_SECONDS=client.comment("Maximum conventional blast smoke duration in seconds. 0 hides it. Updates existing smoke immediately; expired smoke cannot be restored. Local visuals only.")
            .translation("reforged_arsenal.config.duration_seconds")
            .defineInRange("duration_seconds",8,0,60);
        NUCLEAR_SMOKE_SECONDS=client.comment("Nuclear mushroom, dust and fog duration in seconds after impact. Fades over the final 10 seconds. Local visuals only; damage and radiation remain unchanged. Updates existing clouds live.")
            .translation("reforged_arsenal.config.nuclear_duration_seconds").defineInRange("nuclear_duration_seconds",50,0,600);
        LAUNCH_SMOKE_SECONDS=client.comment("Nuclear launch cloud duration from ignition in seconds; trail segments last 60 percent of this time. 0 hides both. Local visuals only, updated live.")
            .translation("reforged_arsenal.config.launch_duration_seconds").defineInRange("launch_duration_seconds",20,0,120);
        client.pop();client.push("camera");
        AUTO_ODIN_CAMERA=client.comment("Automatically show your Odin satellite in the last three seconds before release, then follow the rod. Shift exits and prevents restarting for the same mission.")
            .define("auto_odin_camera",false);
        client.pop(); CLIENT_SPEC=client.build();
    }
    private ArsenalConfig(){}
    public static int cruiseAltitude(){return SERVER_SPEC.isLoaded()?CRUISE_ALTITUDE.get():200;}
    public static int topAttackAltitude(){return SERVER_SPEC.isLoaded()?TOP_ATTACK_ALTITUDE.get():224;}
    public static int nuclearSmokeTicks(){return (CLIENT_SPEC.isLoaded()?NUCLEAR_SMOKE_SECONDS.get():50)*20;}
    public static int smokeTicks(){return (CLIENT_SPEC.isLoaded()?SMOKE_SECONDS.get():8)*20;}
    public static int launchSmokeSeconds(){return CLIENT_SPEC.isLoaded()?LAUNCH_SMOKE_SECONDS.get():20;}
    public static boolean autoOdinCamera(){return CLIENT_SPEC.isLoaded()&&AUTO_ODIN_CAMERA.get();}
    public static void autoOdinCamera(boolean enabled){if(CLIENT_SPEC.isLoaded()){AUTO_ODIN_CAMERA.set(enabled);CLIENT_SPEC.save();}}
}

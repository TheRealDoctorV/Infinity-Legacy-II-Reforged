package dk.reforged.arsenal.client;

/** Separate from detonation smoke: its age begins at ignition, not impact. */
public interface LaunchSmoke {
    double reforged$launchOpacity(double seconds);
}

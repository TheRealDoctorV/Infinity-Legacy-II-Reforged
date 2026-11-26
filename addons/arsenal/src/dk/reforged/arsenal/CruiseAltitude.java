package dk.reforged.arsenal;

import net.minecraft.world.level.Level;
import ua.zentix.incoming.entity.CruiseMissileEntity;
import ua.zentix.incoming.guidance.*;
import ua.zentix.incoming.strike.WeaponSpec;
import ua.zentix.incoming.util.Relief;
import net.minecraft.world.phys.Vec3;
import ua.zentix.incoming.entity.FlightPhase;

/** Absolute cruise floor for missiles; native terrain sensing and terminal guidance remain active. */
public final class CruiseAltitude {
    private CruiseAltitude() {}

    public static boolean applies(CruiseMissileEntity missile) {
        return !(missile instanceof MissileEntity m) || (!m.bomblet && m.variant != 6 && !m.lowApproach());
    }

    public static double limit(Level level, double desired) {
        return limit(level.getMinBuildHeight(), level.getMaxBuildHeight(),
            level.dimensionType().logicalHeight(), level.dimensionType().hasCeiling(), desired);
    }

    static double limit(int bottom, int top, int logicalHeight, boolean roof, double desired) {
        // Nether-like dimensions have a physical roof below their build limit.
        double upper = roof ? Math.min(top - 8, bottom + logicalHeight - 16) : top - 8;
        double lower = Math.min(upper, bottom + 8);
        return Math.max(lower, Math.min(upper, desired));
    }

    public static Craft wrap(Craft delegate, Level level, int cruiseY) {
        return new Craft() {
            public Vec3 position() { return delegate.position(); }
            public FlightController flight() { return delegate.flight(); }
            public AltitudeHold altitude() { return delegate.altitude(); }
            public double speed() { return delegate.speed(); }
            public void setSpeed(double speed) { delegate.setSpeed(speed); }
            public FlightPhase phase() { return delegate.phase(); }
            public int phaseAge() { return delegate.phaseAge(); }
            public void setPhase(FlightPhase phase) { delegate.setPhase(phase); }
            public double relief(int x, int z) { return delegate.relief(x, z); }
            public Relief reliefSurvey() { return delegate.reliefSurvey(); }
            public double clearAlong(Vec3 to, double margin) { return delegate.clearAlong(to, margin); }
            @Override public void holdAltitude(double desired, double gain, WeaponSpec.Handling handling, WeaponSpec.Agility agility) {
                delegate.holdAltitude(limit(level, Math.max(cruiseY, desired)), gain, handling, agility);
            }
        };
    }
}

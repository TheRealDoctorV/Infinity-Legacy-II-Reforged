package dk.reforged.arsenal.client;
import net.minecraft.world.phys.Vec3;
public interface BlastCloud {
    Vec3 reforged$position();
    long reforged$born();
    boolean reforged$pendingSound();
    void reforged$clear();
}

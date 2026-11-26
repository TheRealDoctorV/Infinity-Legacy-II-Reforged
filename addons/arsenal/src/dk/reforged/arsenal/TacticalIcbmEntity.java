package dk.reforged.arsenal;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import ua.zentix.incoming.entity.IcbmEntity;

/** Visual identity only. Native NUKE flight, permissions, ammunition and damage remain inherited. */
public final class TacticalIcbmEntity extends IcbmEntity {
    public TacticalIcbmEntity(EntityType<? extends IcbmEntity> type, Level level) { super(type, level); }
}

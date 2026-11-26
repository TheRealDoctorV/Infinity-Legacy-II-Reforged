package dk.reforged.arsenal.client;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;

/** UUID identity is constant for a flight, including virtual/near transitions; bounded and level-scoped. */
public final class TacticalVisuals {
    private static final LinkedHashSet<UUID> MARKS=new LinkedHashSet<>();
    private static ClientLevel level;
    private static void level() {
        var current=Minecraft.getInstance().level;
        if(current!=level){MARKS.clear();level=current;}
    }
    public static void mark(Collection<UUID> ids) {
        level();MARKS.addAll(ids);
        while(MARKS.size()>2048)MARKS.removeFirst();
    }
    public static boolean contains(UUID id){level();return MARKS.contains(id);}
    public static void clear(){MARKS.clear();level=null;}
}

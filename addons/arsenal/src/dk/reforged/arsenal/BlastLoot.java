package dk.reforged.arsenal;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import java.util.function.BiConsumer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.ExperienceOrb;

/** A synchronous block callback scope, never a radius sweep or a world gamerule. */
@EventBusSubscriber(modid=Arsenal.ID)
public final class BlastLoot {
    private static final ThreadLocal<Boolean> SUPPRESS=new ThreadLocal<>();
    public static final BiConsumer<ItemStack,BlockPos> DISCARD=(stack,pos)->{};
    public static boolean active(){return Boolean.TRUE.equals(SUPPRESS.get());}
    public static boolean enter(){boolean before=active();SUPPRESS.set(true);return before;}
    public static void leave(boolean before){if(before)SUPPRESS.set(true);else SUPPRESS.remove();}
    // Custom mod blocks may bypass the normal block/container drop methods.
    @SubscribeEvent public static void join(EntityJoinLevelEvent e){
        if(active()&&(e.getEntity() instanceof ItemEntity||e.getEntity() instanceof ExperienceOrb))e.setCanceled(true);
    }
}

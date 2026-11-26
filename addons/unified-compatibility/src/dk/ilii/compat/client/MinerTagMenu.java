package dk.ilii.compat.client;

import com.appliedenhancements.client.menu.NetworkItemContextMenu;
import com.appliedenhancements.client.menu.NetworkItemContextMenu.ActionEntry;
import dk.ilii.compat.MinerTagResolver;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class MinerTagMenu {
    private MinerTagMenu() {}
    public static List<ActionEntry> append(NetworkItemContextMenu menu, int x, int y, int width, int height,
                                          List<ActionEntry> original, ItemStack stack) {
        if (stack.isEmpty()) return original;
        List<String> tags = MinerTagResolver.tags(stack);
        List<ActionEntry> entries = new ArrayList<>(original);
        if (!tags.isEmpty()) entries.add(new ActionEntry(Component.literal("Copy Miner Tag"),
            () -> copy(tags.getFirst(), "Tag")));
        if (tags.size() > 1) entries.add(new ActionEntry(Component.literal("Other Miner Tags..."),
            () -> showTags(menu, x, y, width, height, tags.subList(1, tags.size()), 0)));
        String modId = MinerTagResolver.modId(stack);
        entries.add(new ActionEntry(Component.literal("Copy Miner Mod ID"),
            () -> copy(modId, "Mod ID")));
        return entries;
    }
    private static void showTags(NetworkItemContextMenu menu, int x, int y, int width, int height, List<String> tags, int page) {
        // The upstream menu does not scroll; page short lists so every entry stays usable.
        int pageSize = Math.max(1, Math.min(7, (height - 36) / 14 - 2));
        int start = page * pageSize, end = Math.min(tags.size(), start + pageSize);
        List<ActionEntry> entries = new ArrayList<>();
        for (int i = start; i < end; i++) {
            String tag = tags.get(i);
            entries.add(new ActionEntry(Component.literal(tag), () -> copy(tag, "Tag")));
        }
        if (page > 0) entries.add(new ActionEntry(Component.literal("< Previous tags"),
            () -> showTags(menu, x, y, width, height, tags, page - 1)));
        if (end < tags.size()) entries.add(new ActionEntry(Component.literal("More tags >"),
            () -> showTags(menu, x, y, width, height, tags, page + 1)));
        menu.openActions(x, y, width, height, entries);
    }
    private static void copy(String value, String filter) {
        Minecraft mc = Minecraft.getInstance();
        mc.keyboardHandler.setClipboard(value);
        if (mc.player != null) mc.player.displayClientMessage(
            Component.literal("Copied " + value + " - paste into a Digital Miner " + filter + " filter."), false);
    }
}

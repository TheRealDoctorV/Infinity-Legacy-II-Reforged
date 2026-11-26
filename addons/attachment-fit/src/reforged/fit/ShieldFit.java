package reforged.fit;

import com.tacz.guns.api.item.IAttachment;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.client.model.BedrockAttachmentModel;
import com.tacz.guns.client.model.bedrock.BedrockPart;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import java.util.Set;

/** A central opening in the artwork of the lower shield, attached to its existing bridge. */
public final class ShieldFit {
    private static final ResourceLocation SHIELD = ResourceLocation.parse("arip:sangfroid_shield");
    private static final Set<ResourceLocation> GUNS = Set.of(
            ResourceLocation.parse("apdf:mdx2"), ResourceLocation.parse("ccrp:akmn"));
    private static final Set<ResourceLocation> MAGAZINES = Set.of(
            ResourceLocation.parse("tacz:extended_mag_3"), ResourceLocation.parse("arip:coercion"),
            ResourceLocation.parse("ccrp:ammo_mod_hap"), ResourceLocation.parse("tacz:ammo_mod_fmj"),
            ResourceLocation.parse("tacz:ammo_mod_hp"), ResourceLocation.parse("tacz:ammo_mod_i"));
    private static final float BRIDGE_WIDTH = 4.75f;
    private static final float PANEL_WIDTH = 0.42f;
    private static final float PANEL_OFFSET = 3.335f;

    public static boolean applies(ItemStack part, ItemStack weapon) {
        IAttachment attachment = IAttachment.getIAttachmentOrNull(part);
        if (attachment == null || !SHIELD.equals(attachment.getAttachmentId(part))) return false;
        IGun gun = IGun.getIGunOrNull(weapon);
        if (gun == null || !GUNS.contains(gun.getGunId(weapon))) return false;
        var mag = gun.getAttachmentId(weapon, AttachmentType.EXTENDED_MAG);
        return mag != null && MAGAZINES.contains(mag);
    }

    private final BedrockPart bridge;
    private final BedrockPart arm;
    private final PanelCopy second;

    private ShieldFit(BedrockPart bridge, BedrockPart arm) {
        this.bridge=bridge;
        this.arm=arm;
        this.second=new PanelCopy(arm,bridge);
    }

    public static ShieldFit create(BedrockAttachmentModel model) {
        var bridge=model.getNode("shield_bottom");
        var arm=model.getNode("shieldarm_bottom");
        if (bridge==null || arm==null || !bridge.children.contains(arm)) return null;
        return new ShieldFit(bridge,arm);
    }

    public void render(Runnable draw) {
        float originalWidth=bridge.xScale, originalX=arm.x, originalScale=arm.xScale, originalOffset=arm.offsetX;
        if (bridge.children.contains(second)) {
            draw.run();
            return;
        }
        // TaCZ stores x in pixels and offsetX in blocks. Preserve the source pose before it is drawn.
        second.sync();
        bridge.children.add(second);
        try {
            bridge.xScale=originalWidth*BRIDGE_WIDTH;
            setPanel(arm,originalX,originalScale,originalOffset,-1);
            setPanel(second,originalX,originalScale,originalOffset,1);
            draw.run();
        } finally {
            arm.x=originalX;
            arm.xScale=originalScale;
            arm.offsetX=originalOffset;
            bridge.xScale=originalWidth;
            bridge.children.remove(second);
        }
    }

    private static void setPanel(BedrockPart part,float x,float scale,float offset,int sign) {
        part.x=(PANEL_WIDTH*x+sign*PANEL_OFFSET)/BRIDGE_WIDTH;
        part.offsetX=offset*PANEL_WIDTH/BRIDGE_WIDTH;
        part.xScale=scale*PANEL_WIDTH/BRIDGE_WIDTH;
    }

    private static final class PanelCopy extends BedrockPart {
        private final BedrockPart source;
        PanelCopy(BedrockPart source,BedrockPart parent) {
            super(source.name);
            this.source=source;
            this.parent=parent;
            cubes.addAll(source.cubes);
            for (BedrockPart child:source.children) addChild(new PanelCopy(child,this));
        }
        void sync() {
            x=source.x; y=source.y; z=source.z;
            xRot=source.xRot; yRot=source.yRot; zRot=source.zRot;
            offsetX=source.offsetX; offsetY=source.offsetY; offsetZ=source.offsetZ;
            xScale=source.xScale; yScale=source.yScale; zScale=source.zScale;
            visible=source.visible; illuminated=source.illuminated; mirror=source.mirror;
            additionalQuaternion=source.additionalQuaternion;
            for (BedrockPart child:children) ((PanelCopy)child).sync();
        }
    }
}

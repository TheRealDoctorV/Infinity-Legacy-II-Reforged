package dk.reforged.arsenal.client;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import dk.reforged.arsenal.Arsenal;

/** One replaceable server-confirmed launch notice, never a queue of actionbar text. */
@EventBusSubscriber(modid=Arsenal.ID,value=Dist.CLIENT)
public final class LaunchNoticeHud {
    static final State STATE=new State();
    static final int DISPLAY_TICKS=80;
    static final class State {
        private Object world;private long expires;private Component latest;
        boolean accept(Component message,boolean overlay,Object currentWorld,long now){
            if(!overlay||currentWorld==null||!(message.getContents() instanceof TranslatableContents t)
                ||!t.getKey().startsWith("incoming.launched."))return false;
            world=currentWorld;expires=now+DISPLAY_TICKS;latest=message.copy();return true;
        }
        Component current(Object currentWorld,long now){
            if(world!=currentWorld||currentWorld==null||now>=expires){clear();return null;}return latest;
        }
        void clear(){world=null;expires=0;latest=null;}
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void message(ClientChatReceivedEvent.System event){
        var mc=Minecraft.getInstance();
        // Odin is represented by its telemetry card; preserve simultaneous ordinary launch notices.
        if(mc.player!=null&&mc.level!=null&&event.isOverlay()
            &&event.getMessage().getContents() instanceof TranslatableContents t
            &&t.getKey().equals("incoming.launched.reforged_odin")){
            LaunchCountdownHud.clear();event.setCanceled(true);return;
        }
        if(mc.player!=null&&mc.level!=null&&STATE.accept(event.getMessage(),event.isOverlay(),mc.level,mc.level.getGameTime())){
            LaunchCountdownHud.clear();event.setCanceled(true);
        }
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        var mc=Minecraft.getInstance();STATE.current(mc.level,mc.level==null?0:mc.level.getGameTime());
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void render(RenderGuiEvent.Post event){
        var mc=Minecraft.getInstance();var notice=STATE.current(mc.level,mc.level==null?0:mc.level.getGameTime());
        if(notice==null||mc.player==null||mc.options.hideGui||LaunchCountdownHud.remaining()>=0)return;
        draw(event.getGuiGraphics(),notice);
    }
    // Alerts.render uses H-72 for its scaled warning and H-88 for salvo status.
    // Leave both lines and the vanilla actionbar/hotbar untouched below this panel.
    static int panelTop(int screenHeight,int panelHeight){return Math.max(8,screenHeight-panelHeight-110);}
    static void draw(GuiGraphics g,Component notice){
        var font=Minecraft.getInstance().font;int width=Math.min(340,g.guiWidth()-16);
        // Resolve the original translated message but use the panel's readable colour.
        var rows=font.split(Component.literal(notice.getString()),Math.max(24,width-20));
        int lines=Math.min(3,rows.size()),height=27+lines*(font.lineHeight+2);
        int x=(g.guiWidth()-width)/2,y=panelTop(g.guiHeight(),height);
        g.flush();g.pose().pushPose();
        try{
            g.pose().translate(0,0,1100);g.fill(x,y,x+width,y+height,0xf2101511);g.renderOutline(x,y,width,height,MilitaryUi.EDGE);
            g.fill(x,y,x+3,y+height,MilitaryUi.ACCENT);g.drawString(font,"STRIKE LAUNCHED",x+10,y+7,MilitaryUi.ACCENT,false);
            for(int i=0;i<lines;i++)g.drawString(font,rows.get(i),x+10,y+21+i*(font.lineHeight+2),MilitaryUi.LIGHT,false);
            g.flush();
        }finally{g.pose().popPose();}
    }
}

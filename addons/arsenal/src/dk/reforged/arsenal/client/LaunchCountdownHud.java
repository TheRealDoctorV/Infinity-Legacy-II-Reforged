package dk.reforged.arsenal.client;

import java.util.regex.Pattern;
import dk.reforged.arsenal.Arsenal;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import static dk.reforged.arsenal.client.MilitaryUi.*;

/** Presents only the countdown confirmed by our server, never an unacknowledged local launch. */
@EventBusSubscriber(modid=Arsenal.ID,value=Dist.CLIENT)
public final class LaunchCountdownHud {
    private static final Pattern MESSAGE=Pattern.compile("^Launch in ([0-9]{1,2}) s - open console to abort$");
    private static ClientLevel world;
    private static long due;
    private static int initialSeconds;
    public static void clear(){world=null;due=0;initialSeconds=0;}
    public static int remaining(){
        var mc=Minecraft.getInstance();if(world==null||mc.level!=world||mc.player==null)return -1;
        long ticks=due-world.getGameTime();return ticks < -8 ? -1 : (int)Math.max(0,(ticks+19)/20);
    }
    @SubscribeEvent public static void message(ClientChatReceivedEvent.System event){
        if(!event.isOverlay())return;var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null)return;
        if(event.getMessage().getString().equals("Launch countdown cancelled.")){clear();event.setCanceled(true);return;}
        var match=MESSAGE.matcher(event.getMessage().getString());if(!match.matches())return;
        int seconds=Integer.parseInt(match.group(1));if(seconds<1||seconds>60)return;
        if(world!=mc.level||remaining()<0)initialSeconds=seconds;else initialSeconds=Math.max(initialSeconds,seconds);
        world=mc.level;due=world.getGameTime()+seconds*20L;event.setCanceled(true);
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){if(world!=null&&remaining()<0)clear();}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void render(RenderGuiEvent.Post event){
        int seconds=remaining();var mc=Minecraft.getInstance();if(seconds<0||mc.options.hideGui)return;
        draw(event.getGuiGraphics(),seconds,(due-world.getGameTime())/(initialSeconds*20.0));
    }
    static void draw(net.minecraft.client.gui.GuiGraphics g,int seconds,double fraction){
        int width=Math.min(266,g.guiWidth()-20),x=(g.guiWidth()-width)/2,y=12,h=95;
        int accent=seconds<=3?0xffef7050:ACCENT;
        g.flush();g.pose().pushPose();g.pose().translate(0,0,1100);
        g.fill(x,y,x+width,y+h,0xf2101511);g.renderOutline(x,y,width,h,accent);
        g.fill(x+1,y+1,x+width-1,y+3,accent);text(g,"+ LAUNCH SEQUENCE +",x+(width-font().width("+ LAUNCH SEQUENCE +"))/2,y+10,accent);
        String label=seconds==0?"LAUNCH":String.format(java.util.Locale.ROOT,"T - %02d",seconds);
        float scale=Math.min(3f,(width-24f)/Math.max(1,font().width(label)));
        g.pose().pushPose();g.pose().translate(x+(width-font().width(label)*scale)/2,y+29,0);g.pose().scale(scale,scale,1);text(g,label,0,0,accent);g.pose().popPose();
        String help="Open console > ABORT";text(g,help,x+(width-font().width(help))/2,y+68,DIM);
        g.fill(x+10,y+84,x+width-10,y+88,EDGE);
        int progress=(int)((width-20)*Math.max(0,Math.min(1,fraction)));
        g.fill(x+10,y+84,x+10+progress,y+88,accent);g.flush();g.pose().popPose();
    }
}

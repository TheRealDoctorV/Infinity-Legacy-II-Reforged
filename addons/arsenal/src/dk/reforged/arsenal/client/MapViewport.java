package dk.reforged.arsenal.client;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import ua.zentix.incoming.client.screen.*;
import dk.reforged.arsenal.mixin.MapAccess;

/** Render and route input into Incoming's actual map, not a second terrain implementation. */
public final class MapViewport {
    public final MapScreen nativeMap;public final MapAccess api;
    public int x,y,w,h;private final RemoteScreen remote;
    public boolean orbital(){return dk.reforged.arsenal.MissileSpecs.odin(((dk.reforged.arsenal.mixin.RemoteAccess)remote).arsenal$loadout().weapon());}
    public MapViewport(RemoteScreen remote){this.remote=remote;nativeMap=new MapScreen(remote);api=(MapAccess)nativeMap;}
    public void bounds(int x,int y,int w,int h){
        this.x=x;this.y=y;this.w=w;this.h=h;
        nativeMap.init(Minecraft.getInstance(),w,h+112);
        nativeMap.init(Minecraft.getInstance(),w,h+44+api.arsenal$panel());
    }
    public boolean contains(double mx,double my){return mx>=x&&mx<x+w&&my>=y&&my<y+h;}
    public void draw(GuiGraphics g,int mx,int my,float pt){
        MilitaryUi.scissor(g,x,y,x+w,y+h);g.pose().pushPose();g.pose().translate(x,y-44,0);
        nativeMap.renderBackground(g,mx-x,my-y+44,pt);g.pose().popPose();g.disableScissor();
        if(Minecraft.getInstance().player==null)MilitaryUi.text(g,"Map available in your world",x+12,y+12,MilitaryUi.DIM);
    }
    public boolean click(double mx,double my,int button){if(orbital()){api.arsenal$pickingLaunch(false);if(net.minecraft.client.gui.screens.Screen.hasShiftDown()||net.minecraft.client.gui.screens.Screen.hasControlDown())return contains(mx,my);}return contains(mx,my)&&nativeMap.mouseClicked(mx-x,my-y+44,button);}
    public boolean release(double mx,double my,int button){return nativeMap.mouseReleased(mx-x,my-y+44,button);}
    public boolean drag(double mx,double my,int button,double dx,double dy){return nativeMap.mouseDragged(mx-x,my-y+44,button,dx,dy);}
    public boolean scroll(double mx,double my,double sx,double sy){return contains(mx,my)&&nativeMap.mouseScrolled(mx-x,my-y+44,sx,sy);}
    public void zoom(int direction){nativeMap.mouseScrolled(w/2.0,44+h/2.0,0,direction);}
    public void tick(){if(orbital()){api.arsenal$pickingLaunch(false);ua.zentix.incoming.client.map.MapTarget.clearRoute();ua.zentix.incoming.client.map.MapTarget.clearLaunch();}if(Minecraft.getInstance().getConnection()!=null)nativeMap.tick();}
}

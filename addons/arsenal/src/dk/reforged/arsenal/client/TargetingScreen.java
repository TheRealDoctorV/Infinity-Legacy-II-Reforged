package dk.reforged.arsenal.client;
import java.util.Locale;
import dk.reforged.arsenal.TacticalNuke;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import ua.zentix.incoming.client.screen.RemoteScreen;
import ua.zentix.incoming.client.map.*;
import dk.reforged.arsenal.mixin.RemoteAccess;
import static dk.reforged.arsenal.client.MilitaryUi.*;

public final class TargetingScreen extends MilitaryScreen {
    public final RemoteScreen remote;public final RemoteAccess api;public MapViewport map;
    private int side,rx;private Action fire,launch,clear;
    public TargetingScreen(RemoteScreen remote){super("Incoming Targeting Map");this.remote=remote;api=(RemoteAccess)remote;}
    protected void init(){
        size();remote.init(minecraft,lw,lh);side=Math.min(228,Math.max(184,lw/4));rx=lw-side-6;
        if(map==null)map=new MapViewport(remote);map.bounds(8,65,rx-18,lh-111);
        button(rx-85,43,22,18,"+",()->map.zoom(1));button(rx-60,43,22,18,"-",()->map.zoom(-1));button(rx-35,43,22,18,"@",()->map.api.arsenal$center());
        button(lw-100,8,94,22,"< Console",this::onClose);
        int y=lh-171;
        launch=button(rx+10,y,side-20,22,"Set launch site",()->map.api.arsenal$launchButton());launch.visible=!map.orbital()&&map.api.arsenal$launchAllowed();
        clear=button(rx+10,y+27,side-20,22,"Clear route",MapTarget::clearRoute);clear.visible=!map.orbital();
        if(!map.orbital())button(rx+10,y+54,side-20,22,api.arsenal$loadout().nuclear()?(TacticalNuke.is(api.arsenal$loadout())?"Tactical settings":"Nuclear settings"):"Flight / impact",()->minecraft.setScreen(api.arsenal$loadout().nuclear()?new FlightSettingsScreen(remote,this):new CommandScreen(remote))).active=(dk.reforged.arsenal.MissileSpecs.ours(api.arsenal$loadout().weapon())&&api.arsenal$linked()==0)||api.arsenal$loadout().nuclear();
        if(api.arsenal$loadout().nuclear()){
            button(116,43,84,18,"Fit effects",()->map.api.arsenal$fit());button(204,43,96,18,"Extra contours",()->map.api.arsenal$extra(!map.api.arsenal$extra()));
        }
        fire=button(rx,lh-34,side,28,map.orbital()?"OPEN ODIN COMMAND":api.arsenal$linked()>0?"ASSIGN LAUNCHERS":"LAUNCH "+TacticalNuke.name(api.arsenal$loadout()).getString().toUpperCase(Locale.ROOT),this::request);fire.danger=!map.orbital();
    }
    private Action button(int x,int y,int w,int h,String s,Runnable a){return addRenderableWidget(new Action(x,y,w,h,s,a));}
    protected void draw(GuiGraphics g,int mx,int my,float pt){
        panel(g,6,6,lw-12,28,"");text(g,"+ INCOMING / TARGETING MAP",14,15,ACCENT);
        panel(g,6,40,rx-12,lh-82,"OPERATIONS MAP");map.draw(g,mx,my,pt);
        panel(g,rx,40,side,lh-82,"MISSION");var l=api.arsenal$loadout();int x=rx+10;
        fit(g,TacticalNuke.name(l).getString().toUpperCase(Locale.ROOT),x,72,side-48,LIGHT);if(TacticalNuke.is(l))TacticalIcon.draw(g,rx+side-31,70,20);else item(g,ammo(l.weapon()),rx+side-31,70,20);
        text(g,"Count: "+l.count(),x,91,DIM);text(g,"Spread: "+l.spread()+" blocks",x,104,DIM);
        g.hLine(x,rx+side-10,130,EDGE);
        var aim=map.api.arsenal$aim();text(g,aim.isPresent()?"TARGET SELECTED":"SELECT A TARGET",x,141,ACCENT);
        if(aim.isPresent()){
            var p=aim.get();text(g,"X "+(int)Math.floor(p.x())+" / Z "+(int)Math.floor(p.z()),x,155,LIGHT);
            if(minecraft.player!=null&&lh>=384){double dx=p.x-minecraft.player.getX(),dz=p.z-minecraft.player.getZ();text(g,(int)Math.hypot(dx,dz)+" blocks from you",x,168,DIM);}
        }
        int route=MapTarget.route(minecraft.level).size();text(g,map.orbital()?"ORBITAL / FIXED IMPACT":"ROUTE  "+route+" / 5",x,lh-193,DIM);
        if(map.orbital()){var f=OrbitalClient.options;fit(g,"Position "+f.positioning()+"s / Release "+f.releaseDelay()+"s",x,lh-164,side-20,DIM);fit(g,"Fall "+f.fallTime()+"s",x,lh-145,side-20,DIM);}
        launch.setMessage(Component.literal(map.api.arsenal$pickingLaunch()?"Click map for launch":MapTarget.launch(minecraft.level).isPresent()?"Reset launch site":"Set launch site"));
        launch.selected=()->map.api.arsenal$pickingLaunch();clear.active=route>0;fire.active=map.api.arsenal$canFire()&&(!map.orbital()||api.arsenal$linked()==0);
        g.hLine(x,rx+side-10,lh-84,EDGE);fit(g,"Click: target   Drag: pan",x,lh-76,side-20,DIM);fit(g,map.orbital()?"Satellite positions automatically":"Shift-click: route point",x,lh-64,side-20,DIM);fit(g,map.orbital()?"Vertical rod descent":"Right-click: remove point",x,lh-52,side-20,DIM);
        String status=map.api.arsenal$pickingLaunch()?"Click the map to place the launch site":!TerrainTiles.farTerrain()?"Terrain: explored / loaded chunks":"Terrain: distant map data";
        fit(g,status,12,lh-30,rx-24,DIM);fit(g,map.orbital()?"Scroll: zoom  |  Space: center  |  Enter: Odin command":"Scroll: zoom  |  Space: center  |  Enter: launch",12,lh-17,rx-24,DIM);
    }
    public void tick(){map.tick();}
    public void onClose(){minecraft.setScreen(new CommandScreen(remote));}
    private void request(){
        if(map.orbital()){
            if(!map.api.arsenal$canFire()||api.arsenal$linked()>0)return;
            api.arsenal$commit(api.arsenal$loadout().withMode(ua.zentix.incoming.strike.TargetMode.MAP));
            minecraft.setScreen(new OdinScreen(remote));
        }else map.api.arsenal$fire();
    }
    protected boolean click(double x,double y,int b){return super.click(x,y,b)||map.click(x,y,b);}
    protected boolean release(double x,double y,int b){boolean a=super.release(x,y,b);return map.release(x,y,b)||a;}
    protected boolean drag(double x,double y,int b,double dx,double dy){return super.drag(x,y,b,dx,dy)||map.drag(x,y,b,dx,dy);}
    protected boolean scroll(double x,double y,double sx,double sy){return super.scroll(x,y,sx,sy)||map.scroll(x,y,sx,sy);}
    public boolean keyPressed(int key,int scan,int mods){
        if(key==257||key==335){request();return true;}
        if(key==32){map.api.arsenal$center();return true;}
        if(key==256&&map.api.arsenal$pickingLaunch()){map.api.arsenal$launchButton();return true;}
        return super.keyPressed(key,scan,mods);
    }
    public void removed(){if(map!=null)map.nativeMap.removed();}
}

package dk.reforged.arsenal.client;

import java.util.Optional;
import dk.reforged.arsenal.*;
import dk.reforged.arsenal.mixin.RemoteAccess;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;
import ua.zentix.incoming.client.screen.RemoteScreen;
import ua.zentix.incoming.client.map.MapTarget;
import ua.zentix.incoming.strike.*;
import ua.zentix.incoming.net.C2S;
import static dk.reforged.arsenal.client.MilitaryUi.*;

/** Odin's own preflight panel. Native targeting/payment/permissions still own the order. */
public final class OdinScreen extends MilitaryScreen {
    public final RemoteScreen remote;public final RemoteAccess api;
    public MapViewport map;public ScrollPanel controls;OdinHardware.HoldKey launch;
    private int rx,side,viewW,viewH;
    public OdinScreen(RemoteScreen remote){super("Odin Orbital Command");this.remote=remote;api=(RemoteAccess)remote;}
    @Override protected void init(){
        int scroll=controls==null?0:controls.scroll();size();remote.init(minecraft,lw,lh);
        side=Math.min(270,Math.max(230,lw/3));rx=lw-side-10;viewW=rx-20;viewH=lh-160;
        if(map==null)map=new MapViewport(remote);map.bounds(12,60,Math.max(200,viewW),Math.max(140,viewH));
        action(lw-100,11,88,22,"< Arsenal",()->minecraft.setScreen(new CommandScreen(remote)));
        action(rx+10,74,side-20,23,"CHANGE TARGET",()->minecraft.setScreen(new CommandScreen(remote)));
        controls=addRenderableWidget(new ScrollPanel(rx+10,147,side-20,lh-252,"Orbital sequence"));int x=rx+10,w=side-30;
        var options=OrbitalClient.options;boolean allowed=api.arsenal$linked()==0;
        controls.add(new OdinHardware.Fader(x,0,w,"Positioning (s)",3,60,options.positioning(),v->edit(0,v)),0).active=allowed;
        controls.add(new OdinHardware.Fader(x,0,w,"Release delay (s)",0,30,options.releaseDelay(),v->edit(1,v)),32).active=allowed;
        controls.add(new OdinHardware.Fader(x,0,w,"Fall time (s)",2,30,options.fallTime(),v->edit(2,v)),64).active=allowed;
        controls.add(new OdinHardware.Key(x,0,w,22,"Approach: "+new String[]{"North","East","South","West"}[options.heading()],()->edit(3,(OrbitalClient.options.heading()+1)%4)),98).active=allowed;
        controls.add(Checkbox.builder(Component.literal("Auto satellite camera"),font).pos(x,0).maxWidth(w).selected(ArsenalConfig.autoOdinCamera())
            .onValueChange((box,on)->ArsenalConfig.autoOdinCamera(on)).tooltip(Tooltip.create(Component.literal("Show the satellite before release, then follow the rod. Shift returns to you."))).build(),132);
        controls.add(new OdinHardware.Fader(x,0,w,"Rod count",1,30,api.arsenal$loadout().count(),v->{api.arsenal$commit(api.arsenal$loadout().withCount(v));rebuildWidgets();}),163).active=allowed;
        controls.add(new OdinHardware.Fader(x,0,w,"Spread (blocks)",0,150,api.arsenal$loadout().spread(),v->api.arsenal$commit(api.arsenal$loadout().withSpread(v))),195).active=allowed;
        controls.add(new OdinHardware.Key(x,0,w,22,"Reset orbital sequence",()->{OrbitalClient.options=OrbitalOptions.DEFAULT;rebuildWidgets();}),230).active=allowed;
        controls.setScroll(scroll);
        action(10,lh-40,98,28,"ABORT / CLEAR",()->{if(minecraft.getConnection()!=null)PacketDistributor.sendToServer(new C2S.Clear());TestFlightClient.cancel();});
        action(116,lh-40,98,28,"CLOSE PANEL",this::onClose);
        launch=addRenderableWidget(new OdinHardware.HoldKey(rx,lh-74,side,62,this::request));launch.active=ready();
    }
    private Action action(int x,int y,int w,int h,String label,Runnable run){return addRenderableWidget(new OdinHardware.Key(x,y,w,h,label,run));}
    private void edit(int field,int value){if(api.arsenal$linked()==0){OrbitalClient.options=OrbitalClient.options.value(field,value);rebuildWidgets();}}
    public boolean ready(){return minecraft.player!=null&&MissileSpecs.odin(api.arsenal$loadout().weapon())&&api.arsenal$linked()==0&&switch(api.arsenal$loadout().mode()){
        case MAP->map.api.arsenal$canFire();case PLAYER->!api.arsenal$loadout().player().isEmpty();case AIRCRAFT->api.arsenal$aircraft()!=null;default->true;};}
    private void request(){if(!ready())return;if(api.arsenal$loadout().mode()==TargetMode.MAP)map.api.arsenal$fire();else api.arsenal$fire(Waypoints.NONE,Optional.empty());}
    @Override protected void draw(GuiGraphics g,int mx,int my,float pt){
        OrbitalClient.refresh();var mission=OrbitalClient.STATE.primary();int phase=mission==null?-1:mission.status.phase();
        double clock=OrbitalClient.now()+pt,progress=mission==null?0:mission.progress(clock);
        panel(g,10,8,lw-20,30,"");text(g,"+ ODIN / ORBITAL COMMAND",20,19,ACCENT);
        panel(g,10,46,viewW,viewH,"");OrbitalDisplay.globe(g,12,48,viewW-4,viewH-4,phase,progress,clock/20,false);
        int bottom=46+viewH;panel(g,10,bottom+5,viewW,45,"");
        OrbitalDisplay.timeline(g,20,bottom+16,viewW-20,phase,progress);
        panel(g,rx,46,side,lh-134,"MISSION CONTROL");
        var aim=MapTarget.get(minecraft.level);var load=api.arsenal$loadout();
        String target=load.mode()==TargetMode.MAP?aim.map(p->"X "+(int)Math.floor(p.x())+"  Z "+(int)Math.floor(p.z())).orElse("No map target selected"):switch(load.mode()){case LOOK->"Target: where you look";case AROUND_ME->"Target: around you";case PLAYER->"Player: "+load.player();case AIRCRAFT->"Target: selected aircraft";default->"Select a target";};
        fit(g,target,rx+10,105,side-20,LIGHT);
        fit(g,"NEXT ORDER / "+OrbitalClient.options.totalTicks()/20+"s sequence",rx+10,124,side-20,ACCENT);
        launch.active=ready();
        fit(g,api.arsenal$linked()>0?"Unlink ground launchers to use Odin":"Fixed kinetic impact / no fallout",20,lh-58,viewW-20,DIM);
        if(mission!=null){
            String time=phase<3?String.format(java.util.Locale.ROOT,"T-%02d:%02d",mission.totalSeconds(OrbitalClient.now())/60,mission.totalSeconds(OrbitalClient.now())%60):phase==3?"COMPLETE":"ABORTED";
            int tx=10+viewW-font.width(time)-15;text(g,time,tx,62,LIGHT);
            fit(g,OrbitalDisplay.phaseLabel(phase)+mission.number(),20,bottom-33,viewW-30,ACCENT);
        }
    }
    @Override public void tick(){map.tick();launch.active=ready();launch.tick(minecraft.isWindowActive());if(!MissileSpecs.odin(api.arsenal$loadout().weapon()))minecraft.setScreen(new CommandScreen(remote));}
    @Override public void onClose(){minecraft.setScreen(null);}
    @Override public void removed(){if(launch!=null)launch.cancel();if(map!=null)map.nativeMap.removed();}
    @Override protected boolean release(double x,double y,int button){
        var panel=controls;boolean a=super.release(x,y,button);
        if(panel!=null&&panel.isDragging())a=panel.mouseReleased(x,y,button)||a;
        if(launch!=null&&launch.depressed())a=launch.mouseReleased(x,y,button)||a;
        // Finish a depression even if the pointer was dragged off the original key.
        for(var child:children())if(child instanceof OdinHardware.Key key&&key.depressed())a=key.mouseReleased(x,y,button)||a;
        if(panel!=null)for(var child:panel.children())if(child instanceof OdinHardware.Key key&&key.depressed())a=key.mouseReleased(x,y,button)||a;
        return a;
    }
}

package dk.reforged.arsenal.client;

import java.util.*;
import dk.reforged.arsenal.FlightOptions;
import dk.reforged.arsenal.TacticalNuke;
import dk.reforged.arsenal.OrbitalOptions;
import dk.reforged.arsenal.MissileSpecs;
import dk.reforged.arsenal.mixin.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;
import ua.zentix.incoming.client.map.*;
import ua.zentix.incoming.client.screen.RemoteScreen;
import ua.zentix.incoming.net.C2S;
import ua.zentix.incoming.strike.*;
import ua.zentix.incoming.IncomingConfig;
import static dk.reforged.arsenal.client.MilitaryUi.*;

public class CommandScreen extends MilitaryScreen {
    public final RemoteScreen remote;public final RemoteAccess api;public MapViewport map;
    public ScrollPanel arsenalPanel,flightPanel;
    private int left,mid,right,rx,mx,bodyH,choicePage,ticks;private boolean choices;
    private Loadout shown;private Action fire,flightToggle;private List<WeaponType> weapons=List.of();private int arsenalEntries;
    public CommandScreen(RemoteScreen remote){super("Incoming Strike Console");this.remote=remote;api=(RemoteAccess)remote;}
    @Override protected float preferredScale(){return .8f;}
    public Loadout loadout(){return api.arsenal$loadout();}
    protected List<WeaponType> arsenalWeapons(){return WeaponType.menu();}
    private boolean canTune(){return !MissileSpecs.odin(loadout().weapon())&&MissileSpecs.ours(loadout().weapon())&&api.arsenal$linked()==0&&TestFlightClient.permitted();}
    private void tune(int field,int value){if(canTune()){TestFlightClient.options=TestFlightClient.options.value(field,value).enable(true);rebuildWidgets();}}
    private void change(Loadout next){
        if(TacticalNuke.is(loadout())&&next.weapon()!=WeaponType.NUKE)next=next.withNuke(next.nuke().withYield(1));
        if(MissileSpecs.odin(next.weapon())&&loadout().weapon()!=next.weapon()){MapTarget.clearRoute();MapTarget.clearLaunch();}
        api.arsenal$commit(next);rebuildWidgets();
    }
    @Override protected void init(){
        int arsenalScroll=arsenalPanel==null?-1:arsenalPanel.scroll(),flightScroll=flightPanel==null?0:flightPanel.scroll();
        size();remote.init(minecraft,lw,lh);shown=loadout();left=Math.min(146,Math.max(128,lw*18/100));right=Math.min(230,Math.max(208,lw*28/100));
        mx=left+14;rx=lw-right-6;mid=rx-mx-8;bodyH=lh-74;
        if(map==null)map=new MapViewport(remote);
        map.bounds(mx+2,62,mid-4,lh-150);
        choices=shown.mode()==TargetMode.PLAYER||shown.mode()==TargetMode.AIRCRAFT;
        weapons=List.copyOf(arsenalWeapons());arsenalPanel=addRenderableWidget(new ScrollPanel(12,64,left-12,lh-110,"Arsenal"));
        int row=0,selectedRow=0;
        for(WeaponType w:weapons){
            Action b=arsenalPanel.add(new Action(12,0,left-22,20,name(w),()->change(w==WeaponType.NUKE?TacticalNuke.select(loadout(),false):loadout().withWeapon(w))),row*22);
            b.icon=ammo(w);b.selected=()->loadout().weapon()==w&&!TacticalNuke.is(loadout());b.setTooltip(Tooltip.create(w.description()));
            if(w==shown.weapon())selectedRow=row;row++;
            if(w==WeaponType.NUKE){
                Action tactical=arsenalPanel.add(new Action(12,0,left-22,20,"Tactical Nuke",()->change(TacticalNuke.select(loadout(),true))),row*22);
                tactical.iconTexture=TacticalIcon.TEXTURE;tactical.selected=()->TacticalNuke.is(loadout());
                tactical.setTooltip(Tooltip.create(Component.literal("Nuclear strike: 0.01-0.99 kt. Uses Incoming ICBM ammunition.")));
                if(TacticalNuke.is(shown))selectedRow=row;row++;
            }
        }
        arsenalEntries=row;
        arsenalPanel.setScroll(arsenalScroll<0?Math.max(0,selectedRow*22-arsenalPanel.height+22):arsenalScroll);
        int tw=(mid-12)/5;String[] labels={"Look","Around","Player","Aircraft","Map"};TargetMode[] modes=TargetMode.values();
        // Incoming enum order is not assumed here.
        TargetMode[] ordered={TargetMode.LOOK,TargetMode.AROUND_ME,TargetMode.PLAYER,TargetMode.AIRCRAFT,TargetMode.MAP};
        for(int i=0;i<5;i++){TargetMode m=ordered[i];Action b=button(mx+4+i*(tw+1),lh-82,tw,18,labels[i],()->{choicePage=0;change(loadout().withMode(m));});b.selected=()->loadout().mode()==m;}
        if(choices)choiceButtons();
        else{
            button(mx+mid-24,66,18,18,"+",()->map.zoom(1));button(mx+mid-24,86,18,18,"-",()->map.zoom(-1));
            button(mx+mid-24,106,18,18,"@",()->map.api.arsenal$center()).setTooltip(Tooltip.create(Component.literal("Center map on you")));
            button(mx+mid-78,39,72,17,"Expand map",()->minecraft.setScreen(new TargetingScreen(remote)));
        }
        button(rx+10,100,22,20,"-",()->change(loadout().withCount(Math.max(1,loadout().count()-1))));
        button(rx+right-32,100,22,20,"+",()->change(loadout().withCount(Math.min(30,loadout().count()+1))));
        addRenderableWidget(new Slider(rx+38,98,right-76,"Count",1,30,shown.count(),v->change(loadout().withCount(v))));
        addRenderableWidget(new Slider(rx+10,126,right-20,"Spread",0,150,shown.spread(),v->api.arsenal$commit(loadout().withSpread(v))));
        flightPanel=null;flightToggle=null;
        if(!MissileSpecs.odin(shown.weapon())&&MissileSpecs.ours(shown.weapon()))inlineFlight(flightScroll);
        else if(!MissileSpecs.odin(shown.weapon())){
            if(Loadout.carriesNuke(shown.weapon()))button(rx+10,164,right-20,20,shown.nuclear()?"Warhead: nuclear":"Warhead: conventional",()->change(loadout().withNuke(loadout().nuke().withOnCarrier(!loadout().nuke().onCarrier()))));
            if(shown.nuclear())button(rx+10,190,right-20,21,TacticalNuke.is(shown)?"Tactical settings":"Nuclear settings",()->minecraft.setScreen(new FlightSettingsScreen(remote,this)));
        }
        fire=button(rx,lh-28,right,22,MissileSpecs.odin(shown.weapon())?"OPEN ODIN COMMAND":api.arsenal$linked()>0?"ASSIGN LAUNCHERS":"LAUNCH "+TacticalNuke.name(shown).getString().toUpperCase(Locale.ROOT),()->{
            if(MissileSpecs.odin(loadout().weapon()))minecraft.setScreen(new OdinScreen(remote));
            else if(loadout().mode()==TargetMode.MAP)map.api.arsenal$fire();
            else api.arsenal$fire(Waypoints.NONE,Optional.empty());
        });fire.danger=!MissileSpecs.odin(shown.weapon());
        button(rx-84,lh-28,76,22,"ABORT",()->{if(minecraft.getConnection()!=null)PacketDistributor.sendToServer(new C2S.Clear());TestFlightClient.cancel();onClose();});
        button(lw-84,8,52,20,"Settings",()->minecraft.setScreen(new ArsenalSettingsScreen(this)));button(lw-27,8,21,20,"X",this::onClose);
    }
    private void inlineFlight(int scroll){
        boolean allowed=canTune();FlightOptions f=TestFlightClient.options;
        flightToggle=button(rx+10,164,right-20,19,allowed?(f.enabled()?"CUSTOM FLIGHT: ON":"CUSTOM FLIGHT: OFF"):"CUSTOM FLIGHT: UNAVAILABLE",()->{if(canTune()){TestFlightClient.options=TestFlightClient.options.enable(!TestFlightClient.options.enabled());rebuildWidgets();}});
        flightToggle.selected=()->canTune()&&TestFlightClient.options.enabled();flightToggle.active=allowed;
        flightToggle.setTooltip(Tooltip.create(Component.literal(allowed?"Flight edits enable custom flight. Bunker depth works independently.":api.arsenal$linked()>0?"Unlink fixed launchers to use custom flight.":"Creative mode or operator permission is required.")));
        flightPanel=addRenderableWidget(new ScrollPanel(rx+10,202,right-20,lh-248,"Flight settings"));int w=right-30,x=rx+10;int offset=shown.weapon().id()==7?(f.bunkerDepth()>0?62:28):0;
        var timing=flightPanel.add(new Action(x,0,w,18,f.seconds()==0?"Timing: speed":"Timing: flight duration",()->tune(2,TestFlightClient.options.seconds()==0?30:0)),offset+0);timing.active=allowed;
        timing.setTooltip(Tooltip.create(Component.literal("Requested travel time. Long routes may take longer at maximum speed.")));
        var movement=f.seconds()==0?flightPanel.add(new Slider(x,0,w,"Speed (%)",25,300,f.speed(),v->tune(1,v)),offset+24):flightPanel.add(new Slider(x,0,w,"Flight time (s)",5,180,f.seconds(),v->tune(2,v)),offset+24);movement.active=allowed;
        movement.setTooltip(Tooltip.create(Component.literal(f.seconds()==0?"Relative to Incoming's active flight preset.":"Requested travel time. Long routes may take longer at maximum speed.")));
        flightPanel.add(new Slider(x,0,w,"Countdown (s)",0,60,f.delay(),v->tune(3,v)),offset+54).active=allowed;
        String[] profiles={"Auto","Low approach","Top attack"},directions={"Auto","North","East","South","West"};
        var profile=flightPanel.add(new Action(x,0,w,19,"Profile: "+profiles[f.profile()],()->tune(4,(TestFlightClient.options.profile()+1)%3)),offset+86);profile.active=allowed;
        profile.setTooltip(Tooltip.create(Component.literal("Top attack: high approach with a curved dive. Height comes from Arsenal settings.")));
        flightPanel.add(new Action(x,0,w,19,"Approach: "+directions[f.direction()],()->tune(5,(TestFlightClient.options.direction()+1)%5)),offset+109).active=allowed;
        flightPanel.add(new Action(x,0,w,19,"Reset / use defaults",()->{if(canTune()){TestFlightClient.options=FlightOptions.DEFAULT;rebuildWidgets();}}),offset+132).active=allowed;
        if(shown.weapon().id()==7){
            var mode=flightPanel.add(new Action(x,0,w,20,f.bunkerDepth()==0?"BUNKER: AUTO":"BUNKER: FIXED DEPTH",()->{if(canTune()){TestFlightClient.options=TestFlightClient.options.value(6,TestFlightClient.options.bunkerDepth()==0?12:0);rebuildWidgets();}}),0);
            mode.active=allowed;mode.selected=()->TestFlightClient.options.bunkerDepth()>0;
            mode.setTooltip(Tooltip.create(Component.literal("Auto detonates in the first cavity. Fixed depth counts downward from the first solid hit. Bedrock and world limits stop penetration.")));
            if(f.bunkerDepth()>0)flightPanel.add(new Slider(x,0,w,"Depth (blocks)",1,FlightOptions.MAX_DEPTH,f.bunkerDepth(),v->{if(canTune()){TestFlightClient.options=TestFlightClient.options.value(6,v);rebuildWidgets();}}),26).active=allowed;
        }
        flightPanel.setScroll(scroll);
    }
    private void choiceButtons(){
        List<?> list=api.arsenal$choices();lastChoices=List.copyOf(list);int capacity=Math.max(1,(bodyH-85)/23);int pages=Math.max(1,(list.size()+capacity-1)/capacity);choicePage=Math.min(choicePage,pages-1);
        for(int i=choicePage*capacity;i<Math.min(list.size(),(choicePage+1)*capacity);i++){
            ChoiceAccess c=(ChoiceAccess)list.get(i);Action b=button(mx+8,66+(i-choicePage*capacity)*23,mid-16,21,c.arsenal$label().getString(),()->{
                api.arsenal$aircraft(c.arsenal$aircraft());change(c.arsenal$aircraft()==null?loadout().withPlayer(c.arsenal$player()):loadout());
            });b.selected=()->c.arsenal$aircraft()!=null?c.arsenal$aircraft().equals(api.arsenal$aircraft()):c.arsenal$player().equals(loadout().player());
        }
        if(pages>1){button(mx+mid-46,39,18,17,"<",()->{choicePage=(choicePage+pages-1)%pages;rebuildWidgets();});button(mx+mid-24,39,18,17,">",()->{choicePage=(choicePage+1)%pages;rebuildWidgets();});}
    }
    private Action button(int x,int y,int w,int h,String s,Runnable action){return addRenderableWidget(new Action(x,y,w,h,s,action));}
    @Override protected void draw(GuiGraphics g,int x,int y,float pt){
        Loadout l=loadout();panel(g,6,6,lw-12,24,"");text(g,"+ INCOMING",14,14,ACCENT);text(g,"/ STRIKE CONSOLE",94,14,LIGHT);
        panel(g,6,36,left,bodyH,"ARSENAL / "+arsenalEntries);panel(g,mx,36,mid,bodyH,choices?"SELECT TARGET":"TARGETING MAP");panel(g,rx,36,right,bodyH,TacticalNuke.name(l).getString().toUpperCase(Locale.ROOT));
        if(!choices)map.draw(g,x,y,pt);else if(api.arsenal$choices().isEmpty())wrap(g,"No targets available here.",mx+12,83,mid-24,DIM);
        if(!choices){fit(g,MapTarget.get(minecraft.level).map(p->"X: "+(int)Math.floor(p.x())+"   Z: "+(int)Math.floor(p.z())).orElse("Click the map to choose a target"),mx+8,lh-57,mid-16,ACCENT);}
        g.fill(rx+10,64,rx+40,94,INSET);if(TacticalNuke.is(l))TacticalIcon.draw(g,rx+11,65,28);else item(g,ammo(l.weapon()),rx+11,65,28);
        int descY=66,maxY=93;
        String description=TacticalNuke.is(l)?"Small nuclear strike: 0.01-0.99 kt.":switch(l.weapon().id()){case 6->"Heavy conventional blast.";case 7->"Delayed underground blast.";case 8->"12 charges over a wide area.";case 9->"Largest conventional blast.";case 10->"Burst above the target.";case 11->"Blast followed by fire.";case 12->"Orbital tungsten rod.";case 13->"Wide / shallow. No fallout.";default->l.weapon().description().getString();};
        for(var line:font.split(Component.literal(description),right-62)){if(descY+9>maxY)break;g.drawString(font,line,rx+50,descY,DIM,false);descY+=11;}
        g.hLine(rx+10,rx+right-10,156,EDGE);
        if(MissileSpecs.odin(l.weapon())){
            fit(g,api.arsenal$linked()>0?"Unlink ground launchers":OrbitalClient.phase(),rx+10,166,right-20,ACCENT);
        }else if(MissileSpecs.ours(l.weapon())){
            String hint=api.arsenal$linked()>0?"Fixed launchers: native settings":!TestFlightClient.permitted()?"Requires creative / operator":TestFlightClient.options.enabled()?"ON: used for your next launch":"OFF: edit flight values to enable";
            fit(g,hint,rx+10,188,right-20,TestFlightClient.options.enabled()&&canTune()?ACCENT:DIM);
        }else if(l.nuclear()){fit(g,"Nuclear review required",rx+10,220,right-20,ACCENT);if(TacticalNuke.is(l)){fit(g,"Yield: "+dk.reforged.arsenal.SubkilotonYield.input(l.nuke().yieldKt())+" kt",rx+10,240,right-20,LIGHT);fit(g,"Ammo: Incoming ICBM",rx+10,255,right-20,DIM);}}
        else wrap(g,"Incoming's normal flight settings apply.",rx+10,Loadout.carriesNuke(l.weapon())?194:166,right-20,DIM);
        g.hLine(6,lw-6,lh-34,EDGE);fit(g,"TARGET / "+targetText(l),12,lh-20,rx-108,LIGHT);
        fire.active=minecraft.player!=null&&(!MissileSpecs.odin(l.weapon())||api.arsenal$linked()==0)&&switch(l.mode()){
            case MAP->map.api.arsenal$canFire();case PLAYER->!l.player().isEmpty();case AIRCRAFT->api.arsenal$aircraft()!=null;default->true;};
    }
    private String targetText(Loadout l){return switch(l.mode()){
        case MAP->MapTarget.get(minecraft.level).map(p->"X "+(int)Math.floor(p.x())+" / Z "+(int)Math.floor(p.z())).orElse("select a location");
        case PLAYER->l.player().isEmpty()?"choose a player":l.player();case AIRCRAFT->api.arsenal$aircraft()==null?"choose aircraft":"aircraft selected";
        case LOOK->"where you look";case AROUND_ME->"around you";};}
    @Override public void tick(){
        if(!choices)map.tick();
        if(minecraft.getConnection()!=null&&choices){remote.tick();if(ticks++%20==0&&!api.arsenal$choices().equals(lastChoices))rebuildWidgets();}
        if(loadout().weapon()!=shown.weapon()||loadout().mode()!=shown.mode()||TacticalNuke.is(loadout())!=TacticalNuke.is(shown))rebuildWidgets();
    }
    private List<?> lastChoices=List.of();
    protected boolean click(double x,double y,int b){return super.click(x,y,b)||!choices&&map.click(x,y,b);}
    protected boolean release(double x,double y,int b){
        var arsenal=arsenalPanel;var flight=flightPanel;boolean a=super.release(x,y,b);
        if(arsenal.isDragging())a=arsenal.mouseReleased(x,y,b)||a;
        if(flight!=null&&flight.isDragging())a=flight.mouseReleased(x,y,b)||a;
        return (!choices&&map.release(x,y,b))||a;
    }
    protected boolean drag(double x,double y,int b,double dx,double dy){return super.drag(x,y,b,dx,dy)||!choices&&map.drag(x,y,b,dx,dy);}
    protected boolean scroll(double x,double y,double sx,double sy){return super.scroll(x,y,sx,sy)||!choices&&map.scroll(x,y,sx,sy);}
    public void removed(){if(map!=null)map.nativeMap.removed();}
}

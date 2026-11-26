package dk.reforged.arsenal.client;
import dk.reforged.arsenal.*;
import dk.reforged.arsenal.mixin.RemoteAccess;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import ua.zentix.incoming.client.screen.RemoteScreen;
import ua.zentix.incoming.IncomingConfig;
import static dk.reforged.arsenal.client.MilitaryUi.*;

public final class FlightSettingsScreen extends MilitaryScreen {
    private final RemoteScreen remote;private final RemoteAccess api;private final Screen back;
    private FlightOptions draft=TestFlightClient.options;private int x,y;private boolean nuclear,tactical,valid=true;private Action apply;
    public FlightSettingsScreen(RemoteScreen remote,Screen back){super("Flight settings");this.remote=remote;this.api=(RemoteAccess)remote;this.back=back;}
    private boolean canTune(){return TestFlightClient.permitted()&&api.arsenal$linked()==0&&MissileSpecs.ours(api.arsenal$loadout().weapon());}
    private void change(int field,int value){if(canTune()){draft=draft.value(field,value).enable(true);rebuildWidgets();}}
    protected void init(){
        size();x=(lw-612)/2;y=(lh-340)/2;nuclear=api.arsenal$loadout().nuclear();tactical=TacticalNuke.is(api.arsenal$loadout());
        button(x+578,y+7,25,22,"X",this::onClose);
        if(nuclear){nuclearControls();return;}
        Action enabled=button(x+20,y+51,260,22,draft.enabled()?"CUSTOM FLIGHT: ON":"CUSTOM FLIGHT: OFF",()->{if(canTune()){draft=draft.enable(!draft.enabled());rebuildWidgets();}});enabled.active=canTune();
        button(x+332,y+51,260,22,"Reset defaults",()->{if(canTune()){draft=FlightOptions.DEFAULT;rebuildWidgets();}}).active=canTune();
        String[] profiles={"Auto","Low approach","Top attack"};
        for(int i=0;i<3;i++){int p=i;Action b=button(x+20+i*88,y+145,84,23,profiles[i],()->change(4,p));b.selected=()->draft.profile()==p;b.active=canTune();}
        String[] directions={"Auto","North","East","South","West"};
        button(x+20,y+195,260,23,"Approach from: "+directions[draft.direction()],()->change(5,(draft.direction()+1)%5)).active=canTune();
        button(x+332,y+91,260,23,draft.seconds()==0?"TIMING: SPEED":"TIMING: FLIGHT DURATION",()->change(2,draft.seconds()==0?30:0)).active=canTune();
        if(draft.seconds()==0)addRenderableWidget(new Slider(x+332,y+129,260,"Flight speed (%)",25,300,draft.speed(),v->change(1,v))).active=canTune();
        else addRenderableWidget(new Slider(x+332,y+129,260,"Desired flight time (s)",5,180,draft.seconds(),v->change(2,v))).active=canTune();
        addRenderableWidget(new Slider(x+332,y+195,260,"Launch countdown (s)",0,60,draft.delay(),v->change(3,v))).active=canTune();
        apply=button(x+442,y+302,150,26,"APPLY / RETURN",()->{TestFlightClient.options=draft;onClose();});
        button(x+20,y+302,130,26,"Cancel",this::onClose);
    }
    private void nuclearControls(){
        var n=api.arsenal$loadout().nuke();int cap=IncomingConfig.SERVER.nukeMaxYield.get();
        EditBox box=new EditBox(font,x+24,y+80,244,22,Component.literal("Yield in kt"));box.setMaxLength(8);box.setValue(SubkilotonYield.input(n.yieldKt()));box.setFilter(SubkilotonYield::editable);
        valid=TacticalNuke.parse(box.getValue(),cap,tactical).isPresent();api.arsenal$validYield(valid);
        box.setResponder(s->{var value=TacticalNuke.parse(s,IncomingConfig.SERVER.nukeMaxYield.get(),tactical);valid=value.isPresent();api.arsenal$validYield(valid);box.setTextColor(valid?0xFFFFFF:0xFF6060);if(valid)api.arsenal$commit(api.arsenal$loadout().withNuke(api.arsenal$loadout().nuke().withYield(value.getAsInt())));});addRenderableWidget(box);
        String[] presets=tactical?new String[]{"0.1","0.25","0.5"}:new String[]{"1","10","100"};
        for(int i=0;i<presets.length;i++){String v=presets[i];button(x+24+i*84,y+115,76,22,v+" kt",()->box.setValue(v)).active=TacticalNuke.parse(v,cap,tactical).isPresent();}
        if(api.arsenal$loadout().weapon().spec().warhead().chooseBurst())button(x+332,y+80,256,22,n.airBurst()?"Burst: air":"Burst: ground",()->{api.arsenal$commit(api.arsenal$loadout().withNuke(api.arsenal$loadout().nuke().withAirBurst(!api.arsenal$loadout().nuke().airBurst())));rebuildWidgets();});
        apply=button(x+442,y+302,150,26,"RETURN",this::onClose);
    }
    private Action button(int bx,int by,int w,int h,String s,Runnable a){return addRenderableWidget(new Action(bx,by,w,h,s,a));}
    protected void draw(GuiGraphics g,int mx,int my,float pt){
        panel(g,x,y,612,340,nuclear?(tactical?"TACTICAL NUKE / 0.01-0.99 kt":"NUCLEAR SETTINGS"):"CREATIVE FLIGHT SETTINGS");
        if(nuclear){text(g,tactical?"Yield in kt / range: 0.01-0.99":"Yield in kt / server limit: "+IncomingConfig.SERVER.nukeMaxYield.get(),x+24,y+61,DIM);wrap(g,tactical?"Yield: 0.01-0.99 kt. Use a comma or a decimal point.":"Whole kilotons from 1 to the server limit. Choose Tactical Nuke in the arsenal for smaller yields.",x+24,y+155,560,DIM);wrap(g,"Uses Incoming ICBM ammunition. Nuclear review and server limits still apply.",x+24,y+205,560,DIM);if(!valid)text(g,"Enter a valid yield before returning.",x+24,y+265,0xFFFF6060);apply.active=valid;return;}
        wrap(g,"Warhead strength is fixed by missile type.",x+20,y+92,260,ACCENT);
        text(g,"TERMINAL PROFILE",x+20,y+130,DIM);text(g,"FINAL APPROACH",x+20,y+180,DIM);
        wrap(g,"Auto keeps Incoming's guidance. Low approach comes in shallow; top attack aims for a steep final dive.",x+20,y+238,260,DIM);
        wrap(g,"Flight duration adjusts speed for the route. Terrain, turns and speed limits can change arrival time.",x+332,y+238,260,DIM);
        if(!canTune())text(g,"Requires creative/operator and no linked fixed launchers.",x+20,y+281,ACCENT);
        else text(g,"Changing a value enables custom flight. Apply to save.",x+20,y+281,ACCENT);
    }
    public void onClose(){minecraft.setScreen(back);}
}

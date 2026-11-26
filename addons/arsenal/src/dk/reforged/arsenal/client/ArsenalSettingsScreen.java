package dk.reforged.arsenal.client;

import dk.reforged.arsenal.Arsenal;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import ua.zentix.incoming.client.screen.IncomingConfigScreen;
import static dk.reforged.arsenal.client.MilitaryUi.*;

/** Keeps native Incoming settings and the addon's live settings together. */
public final class ArsenalSettingsScreen extends MilitaryScreen {
    private final Screen parent;
    private int x,y,w;
    public ArsenalSettingsScreen(Screen parent){super("Strike Console Settings");this.parent=parent;}
    @Override protected void init(){
        size();w=Math.min(400,lw-32);x=(lw-w)/2;y=(lh-244)/2;
        addRenderableWidget(new Action(x+18,y+62,w-36,24,"Arsenal flight / smoke",()->ModList.get().getModContainerById(Arsenal.ID).ifPresent(c->minecraft.setScreen(new ConfigurationScreen(c,this)))));
        addRenderableWidget(new Action(x+18,y+137,w-36,24,"Incoming settings",()->ModList.get().getModContainerById("incoming").ifPresent(c->minecraft.setScreen(new IncomingConfigScreen(c,this)))));
        addRenderableWidget(new Action(x+18,y+204,w-36,24,"Back to console",this::onClose));
    }
    @Override protected void draw(GuiGraphics g,int mx,int my,float pt){
        panel(g,x,y,w,244,"SETTINGS");
        text(g,"Adjust the next launch without restarting.",x+18,y+38,LIGHT);
        wrap(g,"Cruise and top attack altitude: this world. Smoke: this client.",x+18,y+95,w-36,DIM);
        wrap(g,"Native flight, effects and Incoming options.",x+18,y+171,w-36,DIM);
    }
    @Override public void onClose(){minecraft.setScreen(parent);}
}

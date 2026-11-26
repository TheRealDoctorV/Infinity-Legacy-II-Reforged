package dk.reforged.arsenal.client;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.util.FormattedCharSequence;
import java.util.List;
import org.joml.Vector2i;

/** Keep the layout usable even at unusually high Minecraft GUI scales. */
public abstract class MilitaryScreen extends Screen {
    protected int lw,lh;protected float uiScale;
    private boolean renderingScaled;
    protected MilitaryScreen(String title){super(Component.literal(title));}
    protected float preferredScale(){return 1f;}
    protected void size(){uiScale=Math.min(preferredScale(),Math.min(width/640f,height/360f));lw=(int)(width/uiScale);lh=(int)(height/uiScale);}
    protected abstract void draw(GuiGraphics g,int mx,int my,float pt);
    @Override public final void render(GuiGraphics g,int mx,int my,float pt){
        g.fill(0,0,width,height,MilitaryUi.BG);g.pose().pushPose();g.pose().scale(uiScale,uiScale,1);
        renderingScaled=true;
        try{draw(g,(int)(mx/uiScale),(int)(my/uiScale),pt);super.render(g,(int)(mx/uiScale),(int)(my/uiScale),pt);}
        finally{renderingScaled=false;g.pose().popPose();}
    }
    @Override public void setTooltipForNextRenderPass(List<FormattedCharSequence> lines,ClientTooltipPositioner positioner,boolean focus){
        // Native widgets supply a logical rectangle, but Screen renders deferred tooltips after our pose is restored.
        if(renderingScaled&&uiScale!=1f){
            float scale=uiScale;ClientTooltipPositioner logical=positioner;
            positioner=(sw,sh,mx,my,tw,th)->{
                var p=logical.positionTooltip((int)Math.ceil(sw/scale),(int)Math.ceil(sh/scale),(int)(mx/scale),(int)(my/scale),(int)Math.ceil(tw/scale),(int)Math.ceil(th/scale));
                return new Vector2i((int)Math.floor(p.x()*scale),(int)Math.floor(p.y()*scale));
            };
        }
        super.setTooltipForNextRenderPass(lines,positioner,focus);
    }
    @Override public void renderBackground(GuiGraphics g,int x,int y,float pt){}
    protected boolean click(double x,double y,int b){return super.mouseClicked(x,y,b);}
    protected boolean release(double x,double y,int b){return super.mouseReleased(x,y,b);}
    protected boolean drag(double x,double y,int b,double dx,double dy){return super.mouseDragged(x,y,b,dx,dy);}
    protected boolean scroll(double x,double y,double sx,double sy){return super.mouseScrolled(x,y,sx,sy);}
    @Override public final boolean mouseClicked(double x,double y,int b){return click(x/uiScale,y/uiScale,b);}
    @Override public final boolean mouseReleased(double x,double y,int b){return release(x/uiScale,y/uiScale,b);}
    @Override public final boolean mouseDragged(double x,double y,int b,double dx,double dy){return drag(x/uiScale,y/uiScale,b,dx/uiScale,dy/uiScale);}
    @Override public final boolean mouseScrolled(double x,double y,double sx,double sy){return scroll(x/uiScale,y/uiScale,sx,sy);}
    public boolean isPauseScreen(){return false;}
    public int logicalWidth(){return lw;}public int logicalHeight(){return lh;}public float renderScale(){return uiScale;}
}
